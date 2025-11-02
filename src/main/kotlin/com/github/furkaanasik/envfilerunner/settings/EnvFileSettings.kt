package com.github.furkaanasik.envfilerunner.settings

import com.intellij.openapi.components.*

/**
 * Persistent settings for .env file configurations.
 * Stores the mapping between run configuration names and their .env file paths.
 */
@Service(Service.Level.APP)
@State(
    name = "EnvFileSettings",
    storages = [Storage("envFileRunner.xml")]
)
class EnvFileSettings : PersistentStateComponent<EnvFileSettings.State> {

    private var state = State()

    /**
     * State class that holds the actual settings data.
     */
    data class State(
        // Map of run configuration ID to EnvFileConfig
        var configurations: MutableMap<String, EnvFileConfig> = mutableMapOf()
    )

    /**
     * Configuration for a single run configuration.
     */
    data class EnvFileConfig(
        var enabled: Boolean = false,
        var envFilePath: String = ""
    )

    override fun getState(): State {
        return state
    }

    override fun loadState(state: State) {
        this.state = state
    }

    /**
     * Gets the .env file configuration for a run configuration.
     */
    fun getConfig(configId: String): EnvFileConfig {
        return state.configurations.getOrDefault(configId, EnvFileConfig())
    }

    /**
     * Saves the .env file configuration for a run configuration.
     */
    fun setConfig(configId: String, config: EnvFileConfig) {
        state.configurations[configId] = config
    }

    /**
     * Checks if .env file is enabled for a run configuration.
     */
    fun isEnabled(configId: String): Boolean {
        return state.configurations[configId]?.enabled ?: false
    }

    /**
     * Gets the .env file path for a run configuration.
     */
    fun getEnvFilePath(configId: String): String {
        return state.configurations[configId]?.envFilePath ?: ""
    }

    /**
     * Sets the enabled state for a run configuration.
     */
    fun setEnabled(configId: String, enabled: Boolean) {
        val config = getConfig(configId)
        config.enabled = enabled
        setConfig(configId, config)
    }

    /**
     * Sets the .env file path for a run configuration.
     */
    fun setEnvFilePath(configId: String, path: String) {
        val config = getConfig(configId)
        config.envFilePath = path
        setConfig(configId, config)
    }

    /**
     * Removes the configuration for a run configuration.
     */
    fun removeConfig(configId: String) {
        state.configurations.remove(configId)
    }

    companion object {
        fun getInstance(): EnvFileSettings {
            return service()
        }
    }
}
