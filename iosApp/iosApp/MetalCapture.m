#import <TargetConditionals.h>
#if DEBUG && !TARGET_OS_SIMULATOR
#import <Metal/Metal.h>
#import <objc/runtime.h>

static id<MTLLibrary> (*compileLibrary)(id, SEL, NSString *, MTLCompileOptions *, NSError **) NS_RETURNS_RETAINED;
static id<MTLFunction> (*makeFunction)(id, SEL, NSString *) NS_RETURNS_RETAINED;
static id<MTLRenderPipelineState> (*makePipeline)(id, SEL, MTLRenderPipelineDescriptor *, NSError **) NS_RETURNS_RETAINED;
static NSMutableOrderedSet *sources, *pipelines;
static dispatch_queue_t queue;
static char sourceKey;

static void *hook(Class class, SEL selector, IMP replacement) {
    Method method = class_getInstanceMethod(class, selector);
    IMP original = method_getImplementation(method);
    class_replaceMethod(class, selector, replacement, method_getTypeEncoding(method));
    return original;
}

static NSString *capturePath(void) {
    return [NSHomeDirectory() stringByAppendingPathComponent:@"Library/Caches/MetalShaders.zlib"];
}

static id<MTLFunction> captureFunction(id library, SEL selector, NSString *name) NS_RETURNS_RETAINED {
    id<MTLFunction> function = makeFunction(library, selector, name);
    if (function) objc_setAssociatedObject(function, &sourceKey, objc_getAssociatedObject(library, &sourceKey), OBJC_ASSOCIATION_RETAIN);
    return function;
}

static id<MTLLibrary> captureLibrary(id device, SEL selector, NSString *source, MTLCompileOptions *options, NSError **error) NS_RETURNS_RETAINED {
    id<MTLLibrary> library = compileLibrary(device, selector, source, options, error);
    if (!library || options.languageVersion != MTLLanguageVersion2_3 || !options.fastMathEnabled ||
        options.preserveInvariance || options.preprocessorMacros.count) return library;

    static dispatch_once_t once;
    dispatch_once(&once, ^{
        makeFunction = hook(object_getClass(library), @selector(newFunctionWithName:), (IMP)captureFunction);
    });
    objc_setAssociatedObject(library, &sourceKey, source.copy, OBJC_ASSOCIATION_RETAIN);
    return library;
}

static id<MTLRenderPipelineState> capturePipeline(id device, SEL selector, MTLRenderPipelineDescriptor *descriptor, NSError **error) NS_RETURNS_RETAINED {
    id<MTLRenderPipelineState> state = makePipeline(device, selector, descriptor, error);
    NSString *vertex = objc_getAssociatedObject(descriptor.vertexFunction, &sourceKey);
    NSString *fragment = objc_getAssociatedObject(descriptor.fragmentFunction, &sourceKey);
    if (!state || !vertex || (descriptor.fragmentFunction && !fragment)) return state;

    NSMutableArray *layouts = [NSMutableArray new], *attributes = [NSMutableArray new];
    for (NSUInteger i = 0; i < 31; i++) {
        MTLVertexBufferLayoutDescriptor *layout = descriptor.vertexDescriptor.layouts[i];
        if (layout.stride) [layouts addObject:@{@"index": @(i), @"stride": @(layout.stride), @"step": @(layout.stepFunction)}];
        MTLVertexAttributeDescriptor *attribute = descriptor.vertexDescriptor.attributes[i];
        if (attribute.format) [attributes addObject:@{@"index": @(i), @"buffer": @(attribute.bufferIndex), @"offset": @(attribute.offset), @"format": @(attribute.format)}];
    }
    MTLRenderPipelineColorAttachmentDescriptor *color = descriptor.colorAttachments[0];
    NSMutableDictionary *pipeline = @{
        @"samples": @(descriptor.rasterSampleCount),
        @"depth": @(descriptor.depthAttachmentPixelFormat),
        @"stencil": @(descriptor.stencilAttachmentPixelFormat),
        @"layouts": layouts,
        @"attributes": attributes,
        @"color": @{
            @"format": @(color.pixelFormat),
            @"blending": @(color.blendingEnabled),
            @"operation": @(color.rgbBlendOperation),
            @"source": @(color.sourceRGBBlendFactor),
            @"destination": @(color.destinationRGBBlendFactor),
            @"mask": @(color.writeMask),
        },
    }.mutableCopy;
    dispatch_async(queue, ^{
        [sources addObject:vertex];
        pipeline[@"vertex"] = @([sources indexOfObject:vertex]);
        if (fragment) {
            [sources addObject:fragment];
            pipeline[@"fragment"] = @([sources indexOfObject:fragment]);
        }
        if ([pipelines containsObject:pipeline]) return;
        [pipelines addObject:pipeline];

        NSData *data = [NSJSONSerialization dataWithJSONObject:@{@"sources": sources.array, @"pipelines": pipelines.array} options:0 error:nil];
        NSData *compressed = [data compressedDataUsingAlgorithm:NSDataCompressionAlgorithmZlib error:nil];
        if (![compressed writeToFile:capturePath() atomically:YES]) NSLog(@"Metal capture failed");
    });
    return state;
}

__attribute__((constructor))
static void installMetalCapture(void) {
    @autoreleasepool {
        if (![NSProcessInfo.processInfo.arguments containsObject:@"-captureMetal"]) return;
        NSString *path = [NSFileManager.defaultManager fileExistsAtPath:capturePath()] ? capturePath() : [NSBundle.mainBundle pathForResource:@"MetalShaders" ofType:@"zlib"];
        NSData *data = [[NSData dataWithContentsOfFile:path] decompressedDataUsingAlgorithm:NSDataCompressionAlgorithmZlib error:nil];
        NSDictionary *shaders = data ? [NSJSONSerialization JSONObjectWithData:data options:0 error:nil] : nil;
        sources = [NSMutableOrderedSet orderedSetWithArray:shaders[@"sources"] ?: @[]];
        pipelines = [NSMutableOrderedSet orderedSetWithArray:shaders[@"pipelines"] ?: @[]];
        queue = dispatch_queue_create("MetalCapture", DISPATCH_QUEUE_SERIAL);

        Class device = object_getClass(MTLCreateSystemDefaultDevice());
        compileLibrary = hook(device, @selector(newLibraryWithSource:options:error:), (IMP)captureLibrary);
        makePipeline = hook(device, @selector(newRenderPipelineStateWithDescriptor:error:), (IMP)capturePipeline);
    }
}
#endif
