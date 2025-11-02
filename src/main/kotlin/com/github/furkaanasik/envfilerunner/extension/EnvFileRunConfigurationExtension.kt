package com.github.furkaanasik.envfilerunner.extension

import com.github.furkaanasik.envfilerunner.parser.EnvFileParser
import com.github.furkaanasik.envfilerunner.parser.VariableReplacer
import com.github.furkaanasik.envfilerunner.settings.EnvFileSettings
import com.github.furkaanasik.envfilerunner.ui.EnvFileConfigurable
import com.intellij.execution.ExecutionException
import com.intellij.execution.RunConfigurationExtension
import com.intellij.execution.configurations.JavaParameters
import com.intellij.execution.configurations.RunConfigurationBase
import com.intellij.execution.configurations.RunnerSettings
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.options.SettingsEditorGroup
import org.jdom.Element

/**
 * Extension that integrates .env file support into IntelliJ run configurations.
 * This extension is invoked before a run configuration is executed.
 */
class EnvFileRunConfigurationExtension : RunConfigurationExtension() {

    private val logger = thisLogger()

    companion object {
        private const val EXTENSION_ID = "com.github.furkaanasik.envfilerunner"
    }

    override fun getSerializationId(): String {
        return EXTENSION_ID
    }

    /**
     * Determines if this extension is applicable to the given run configuration.
     * Currently supports all Java-based run configurations.
     */
    override fun isApplicableFor(configuration: RunConfigurationBase<*>): Boolean {
        // Apply to all configurations that use JavaParameters
        return true
    }

    /**
     * Determines if this extension is enabled for the given run configuration.
     * This controls whether updateJavaParameters is called, not whether UI is shown.
     */
    override fun isEnabledFor(
        applicableConfiguration: RunConfigurationBase<*>,
        runnerSettings: RunnerSettings?
    ): Boolean {
        // Always return true so the extension is active and UI is shown
        // The actual enabled state is controlled by the checkbox in the UI
        return true
    }

    /**
     * Called before the run configuration is executed.
     * This is where we load the .env file and replace variables.
     */
    @Throws(ExecutionException::class)
    override fun <T : RunConfigurationBase<*>> updateJavaParameters(
        configuration: T,
        params: JavaParameters,
        runnerSettings: RunnerSettings?
    ) {
        val settings = EnvFileSettings.getInstance()
        val configId = getConfigurationId(configuration)

        // Check if .env file support is enabled for this configuration
        if (!settings.isEnabled(configId)) {
            logger.debug("EnvFile is not enabled for configuration: ${configuration.name}")
            return
        }

        val envFilePath = settings.getEnvFilePath(configId)
        if (envFilePath.isEmpty()) {
            logger.warn("EnvFile is enabled but no path is set for configuration: ${configuration.name}")
            return
        }

        logger.info("Loading .env file for configuration '${configuration.name}': $envFilePath")

        // Parse the .env file
        val envMap = EnvFileParser.parse(envFilePath)
        if (envMap.isEmpty()) {
            logger.warn("No environment variables loaded from: $envFilePath")
            return
        }

        logger.info("Loaded ${envMap.size} variables from .env file")

        // Get current environment variables
        val currentEnv = params.env

        // First, add all variables from .env file to environment
        envMap.forEach { (key, value) ->
            if (!currentEnv.containsKey(key)) {
                currentEnv[key] = value
                println("➕ EnvFile: Added $key=$value")
            }
        }

        // Then, replace ${} patterns in environment variables with .env values
        val replacedEnv = VariableReplacer.replaceInMap(currentEnv, envMap)

        // Update the environment variables
        currentEnv.clear()
        currentEnv.putAll(replacedEnv)

        logger.info("Environment variables updated with .env file values")
    }

    /**
     * Creates the settings editor for this extension.
     */
    @Suppress("UNCHECKED_CAST")
    override fun <P : RunConfigurationBase<*>> createEditor(configuration: P): SettingsEditor<P> {
        return EnvFileConfigurable<P>() as SettingsEditor<P>
    }

    /**
     * Reads extension-specific settings from XML.
     */
    override fun readExternal(runConfiguration: RunConfigurationBase<*>, element: Element) {
        val settings = EnvFileSettings.getInstance()
        val configId = getConfigurationId(runConfiguration)

        val enabled = element.getAttributeValue("enabled")?.toBoolean() ?: false
        val path = element.getAttributeValue("envFilePath") ?: ""

        settings.setEnabled(configId, enabled)
        settings.setEnvFilePath(configId, path)

        println("📥 EnvFile: readExternal for '$configId' - enabled=$enabled, path=$path")
        logger.debug("Loaded settings for ${runConfiguration.name}: enabled=$enabled, path=$path")
    }

    /**
     * Writes extension-specific settings to XML.
     */
    override fun writeExternal(runConfiguration: RunConfigurationBase<*>, element: Element) {
        val settings = EnvFileSettings.getInstance()
        val configId = getConfigurationId(runConfiguration)

        val config = settings.getConfig(configId)

        element.setAttribute("enabled", config.enabled.toString())
        element.setAttribute("envFilePath", config.envFilePath)

        println("📤 EnvFile: writeExternal for '$configId' - enabled=${config.enabled}, path=${config.envFilePath}")
        logger.debug("Saved settings for ${runConfiguration.name}: enabled=${config.enabled}, path=${config.envFilePath}")
    }

    /**
     * Generates a unique ID for a run configuration.
     */
    private fun getConfigurationId(configuration: RunConfigurationBase<*>): String {
        // Use a combination of type and name to create a unique ID
        return "${configuration.type.id}:${configuration.name}"
    }
}
