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

        DispatchQueue.global(qos: .utility).asyncAfter(deadline: .now() + 1) {
            let cache = FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)[0]
            let marker = cache.appendingPathComponent("MetalWarmup")
            let version = Bundle.main.bundlePath + ProcessInfo.processInfo.operatingSystemVersionString
            guard (try? String(contentsOf: marker, encoding: .utf8)) != version,
                  let data = try? NSData(contentsOf: url).decompressed(using: .zlib) as Data,
                  let shaders = try? JSONDecoder().decode(Shaders.self, from: data),
                  let device = MTLCreateSystemDefaultDevice() else { return }

            let options = MTLCompileOptions()
            options.languageVersion = .version2_3
            for pipeline in shaders.pipelines {
                autoreleasepool {
                    try? pipeline.prepare(on: device, options: options)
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
        struct Attribute: Decodable {
            let index, offset: Int
            let format: UInt
        }

        let index, stride: Int
        let instance: Bool
        let attributes: [Attribute]
    }

    let vertex, fragment: String
    let multisample, mask: Bool
    let layouts: [Layout]

    func prepare(on device: MTLDevice, options: MTLCompileOptions) throws {
        let descriptor = MTLRenderPipelineDescriptor()
        let vertices = MTLVertexDescriptor()
        for layout in layouts {
            let buffer = vertices.layouts[layout.index]!
            buffer.stride = layout.stride
            buffer.stepFunction = layout.instance ? .perInstance : .perVertex
            for attribute in layout.attributes {
                guard let format = MTLVertexFormat(rawValue: attribute.format) else { return }
                let input = vertices.attributes[attribute.index]!
                input.bufferIndex = layout.index
                input.offset = attribute.offset
                input.format = format
            }
        }
        descriptor.vertexDescriptor = vertices
        descriptor.rasterSampleCount = multisample ? 4 : 1
        descriptor.depthAttachmentPixelFormat = multisample ? .depth32Float_stencil8 : .depth16Unorm
        descriptor.stencilAttachmentPixelFormat = multisample ? .depth32Float_stencil8 : .invalid
        let color = descriptor.colorAttachments[0]!
        color.pixelFormat = .bgra8Unorm
        color.isBlendingEnabled = true
        color.sourceRGBBlendFactor = mask ? .zero : .one
        color.sourceAlphaBlendFactor = color.sourceRGBBlendFactor
        color.destinationRGBBlendFactor = mask ? .sourceAlpha : .oneMinusSourceAlpha
        color.destinationAlphaBlendFactor = color.destinationRGBBlendFactor
        descriptor.vertexFunction = try device.makeLibrary(source: vertex, options: options).makeFunction(name: "vertexMain")
        descriptor.fragmentFunction = try device.makeLibrary(source: fragment, options: options).makeFunction(name: "fragmentMain")
        _ = try device.makeRenderPipelineState(descriptor: descriptor)
    }
}
