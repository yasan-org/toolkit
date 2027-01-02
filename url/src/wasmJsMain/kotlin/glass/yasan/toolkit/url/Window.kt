package glass.yasan.toolkit.url

@JsName("window")
internal external object Window {
    @OptIn(ExperimentalWasmJsInterop::class)
    fun open(url: String, target: String): JsAny?
}