rootProject.name = "plugin-hider"

gradle.extra.apply {
    set("pluginName", "plugin-hider")
    set("pluginVersion", "1.0.0")
    set("pluginGroup", "razbary.hider")
    set("pluginMain", "razbary.hider.hider.PluginHider")
    set("pluginApi", "26.2")
    set("pluginJava", 25)
    set("pluginAuthor", "Razbary")
    set("pluginDescription", "Simple plugin hider created by Razbary using my own plugin template at https://github.com/razbary/plugin-template")
}
