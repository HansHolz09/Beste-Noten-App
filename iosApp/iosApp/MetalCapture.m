#import <TargetConditionals.h>
#if DEBUG && !TARGET_OS_SIMULATOR
#import <Metal/Metal.h>
#import <objc/runtime.h>

static id<MTLLibrary> (*compileLibrary)(id, SEL, NSString *, MTLCompileOptions *, NSError **) NS_RETURNS_RETAINED;
static dispatch_queue_t queue;

static id<MTLLibrary> capture(id device, SEL selector, NSString *source, MTLCompileOptions *options, NSError **error) NS_RETURNS_RETAINED {
    id<MTLLibrary> library = compileLibrary(device, selector, source, options, error);
    if (!library || options.languageVersion != MTLLanguageVersion2_3 || !options.fastMathEnabled ||
        options.preserveInvariance || options.preprocessorMacros.count) return library;

    NSString *code = source.copy;
    dispatch_async(queue, ^{
        static NSMutableOrderedSet *shaders;
        if (!shaders) shaders = [NSMutableOrderedSet new];
        if ([shaders containsObject:code]) return;
        [shaders addObject:code];

        NSData *data = [NSJSONSerialization dataWithJSONObject:@{@"sources": shaders.array, @"pipelines": @[]} options:0 error:nil];
        NSData *compressed = [data compressedDataUsingAlgorithm:NSDataCompressionAlgorithmZlib error:nil];
        NSString *path = [NSHomeDirectory() stringByAppendingPathComponent:@"Library/Caches/MetalShaders.zlib"];
        if (![compressed writeToFile:path atomically:YES]) NSLog(@"Metal capture failed");
    });
    return library;
}

__attribute__((constructor))
static void installMetalCapture(void) {
    @autoreleasepool {
        if (![NSProcessInfo.processInfo.arguments containsObject:@"-captureMetal"]) return;
        Class device = object_getClass(MTLCreateSystemDefaultDevice());
        SEL selector = @selector(newLibraryWithSource:options:error:);
        Method method = class_getInstanceMethod(device, selector);
        if (!method) return;
        queue = dispatch_queue_create("MetalCapture", DISPATCH_QUEUE_SERIAL);
        compileLibrary = (void *)method_getImplementation(method);
        class_replaceMethod(device, selector, (IMP)capture, method_getTypeEncoding(method));
    }
}
#endif
