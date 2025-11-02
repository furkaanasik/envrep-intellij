package com.github.furkaanasik.envfilerunner.ui

import com.github.furkaanasik.envfilerunner.settings.EnvFileSettings
import com.intellij.execution.configurations.RunConfigurationBase
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.FormBuilder
import java.awt.BorderLayout
import javax.swing.JComponent
import javax.swing.JPanel

/**
 * UI component for configuring .env file settings in run configurations.
 * This appears in the Run/Debug Configurations dialog.
 */
class EnvFileConfigurable<T : RunConfigurationBase<*>> : SettingsEditor<T>() {

    private val enableCheckBox = JBCheckBox("Enable .env file")
    private val envFilePathField = TextFieldWithBrowseButton()
    private val infoLabel = JBLabel("<html>Use <code>\${VAR_NAME}</code> syntax in environment variables to reference values from .env file</html>")

    private lateinit var currentConfiguration: T

    init {
        setupUI()
    }

    private fun setupUI() {
        // Configure the file chooser
        val fileChooserDescriptor = FileChooserDescriptorFactory.createSingleFileDescriptor()
            .withTitle("Select .env File")
            .withDescription("Choose the .env file to load environment variables from")
            .withShowHiddenFiles(true)  // Show hidden files like .env

        envFilePathField.addActionListener {
            val file = com.intellij.openapi.fileChooser.FileChooser.chooseFile(
                fileChooserDescriptor,
                null,
                null
            )
            file?.let {
                envFilePathField.text = it.path
            }
        }

        // Enable/disable path field based on checkbox
        enableCheckBox.addActionListener {
            envFilePathField.isEnabled = enableCheckBox.isSelected
            fireEditorStateChanged()
        }

        // Notify when text field changes
        envFilePathField.textField.document.addDocumentListener(object : javax.swing.event.DocumentListener {
            override fun insertUpdate(e: javax.swing.event.DocumentEvent?) = fireEditorStateChanged()
            override fun removeUpdate(e: javax.swing.event.DocumentEvent?) = fireEditorStateChanged()
            override fun changedUpdate(e: javax.swing.event.DocumentEvent?) = fireEditorStateChanged()
        })

        // Initially disable the path field
        envFilePathField.isEnabled = false
    }

    override fun createEditor(): JComponent {
        val panel = FormBuilder.createFormBuilder()
            .addComponent(enableCheckBox)
            .addLabeledComponent("&.env file path:", envFilePathField, 1, false)
            .addComponentToRightColumn(infoLabel, 1)
            .addComponentFillVertically(JPanel(), 0)
            .panel

        val mainPanel = JPanel(BorderLayout())
        mainPanel.add(panel, BorderLayout.NORTH)

        return mainPanel
    }

    override fun resetEditorFrom(configuration: T) {
        currentConfiguration = configuration
        val settings = EnvFileSettings.getInstance()
        val configId = getConfigurationId(configuration)

        val config = settings.getConfig(configId)

        enableCheckBox.isSelected = config.enabled
        envFilePathField.text = config.envFilePath
        envFilePathField.isEnabled = config.enabled

        println("📖 EnvFile: Reset editor from '$configId' - enabled=${config.enabled}, path=${config.envFilePath}")
    }

    override fun applyEditorTo(configuration: T) {
        val settings = EnvFileSettings.getInstance()
        // Use currentConfiguration which has the actual name, not the template
        val configId = getConfigurationId(currentConfiguration)

        val config = EnvFileSettings.EnvFileConfig(
            enabled = enableCheckBox.isSelected,
            envFilePath = envFilePathField.text.trim()
        )

        settings.setConfig(configId, config)

        println("✅ EnvFile: Applied settings for '$configId' - enabled=${config.enabled}, path=${config.envFilePath}")

        // Notify that the configuration has changed
        fireEditorStateChanged()
    }

    /**
     * Generates a unique ID for a run configuration.
     */
    private fun getConfigurationId(configuration: T): String {
        return "${configuration.type.id}:${configuration.name}"
    }
}
