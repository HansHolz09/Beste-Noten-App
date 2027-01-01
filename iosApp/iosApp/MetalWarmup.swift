import Foundation
import Metal

enum MetalWarmup {
    static func start() {
        _ = scheduled
    }

    private static let scheduled: Void = {
        #if !targetEnvironment(simulator)
        #if DEBUG
        if ProcessInfo.processInfo.arguments.contains("-captureMetal") { return }
        #endif
        guard let url = Bundle.main.url(forResource: "MetalShaders", withExtension: "zlib") else { return }

        DispatchQueue.global().asyncAfter(deadline: .now() + 1) {
            let cache = FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)[0]
            let marker = cache.appendingPathComponent("MetalWarmup")
            let version = Bundle.main.bundlePath + ProcessInfo.processInfo.operatingSystemVersionString
            guard (try? String(contentsOf: marker, encoding: .utf8)) != version,
                  let data = try? NSData(contentsOf: url).decompressed(using: .zlib) as Data,
                  let shaders = try? JSONDecoder().decode(Shaders.self, from: data),
                  let device = MTLCreateSystemDefaultDevice() else { return }

            let options = MTLCompileOptions()
            options.languageVersion = .version2_3
            DispatchQueue.concurrentPerform(iterations: 2) { worker in
                for index in stride(from: worker, to: shaders.pipelines.count, by: 2) {
                    autoreleasepool {
                        try? shaders.pipelines[index].prepare(on: device, sources: shaders.sources, options: options)
                    }
                }
            }
            for source in shaders.sources {
                autoreleasepool {
                    _ = try? device.makeLibrary(source: source, options: options)
                }
            }
            try? version.write(to: marker, atomically: true, encoding: .utf8)
        }
        #endif
    }()
}

private struct Shaders: Decodable {
    let pipelines: [Pipeline]
    let sources: [String]
}

private struct Pipeline: Decodable {
    struct Layout: Decodable {
        let index, stride: Int
        let step: UInt
    }

    struct Attribute: Decodable {
        let index, buffer, offset: Int
        let format: UInt
    }

    struct Color: Decodable {
        let format, operation, source, destination, mask: UInt
        let blending: Bool
    }

    let vertex: Int
    let fragment: Int?
    let samples: Int
    let depth, stencil: UInt
    let layouts: [Layout]
    let attributes: [Attribute]
    let color: Color

    func prepare(on device: MTLDevice, sources: [String], options: MTLCompileOptions) throws {
        let descriptor = MTLRenderPipelineDescriptor()
        let vertices = MTLVertexDescriptor()
        for layout in layouts {
            let buffer = vertices.layouts[layout.index]!
            buffer.stride = layout.stride
            buffer.stepFunction = MTLVertexStepFunction(rawValue: layout.step)!
        }
        for attribute in attributes {
            let input = vertices.attributes[attribute.index]!
            input.bufferIndex = attribute.buffer
            input.offset = attribute.offset
            input.format = MTLVertexFormat(rawValue: attribute.format)!
        }
        descriptor.vertexDescriptor = vertices
        descriptor.rasterSampleCount = samples
        descriptor.depthAttachmentPixelFormat = MTLPixelFormat(rawValue: depth)!
        descriptor.stencilAttachmentPixelFormat = MTLPixelFormat(rawValue: stencil)!
        let attachment = descriptor.colorAttachments[0]!
        attachment.pixelFormat = MTLPixelFormat(rawValue: color.format)!
        attachment.isBlendingEnabled = color.blending
        attachment.rgbBlendOperation = MTLBlendOperation(rawValue: color.operation)!
        attachment.alphaBlendOperation = attachment.rgbBlendOperation
        attachment.sourceRGBBlendFactor = MTLBlendFactor(rawValue: color.source)!
        attachment.sourceAlphaBlendFactor = attachment.sourceRGBBlendFactor
        attachment.destinationRGBBlendFactor = MTLBlendFactor(rawValue: color.destination)!
        attachment.destinationAlphaBlendFactor = attachment.destinationRGBBlendFactor
        attachment.writeMask = MTLColorWriteMask(rawValue: color.mask)
        descriptor.vertexFunction = try device.makeLibrary(source: sources[vertex], options: options).makeFunction(name: "vertexMain")
        if let fragment {
            descriptor.fragmentFunction = try device.makeLibrary(source: sources[fragment], options: options).makeFunction(name: "fragmentMain")
        }
        _ = try device.makeRenderPipelineState(descriptor: descriptor)
    }
}
