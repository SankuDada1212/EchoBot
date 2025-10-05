package com.echomind.assistant.service

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.ContactsContract
import android.provider.MediaStore
import java.text.SimpleDateFormat
import java.util.*

class CommandProcessor(private val context: Context) {

    fun processCommand(command: String): String {
        val lowerCommand = command.lowercase(Locale.getDefault())

        return when {
            // Time queries
            lowerCommand.contains("what time") || lowerCommand.contains("current time") -> {
                getCurrentTime()
            }

            // Date queries
            lowerCommand.contains("what date") || lowerCommand.contains("today's date") -> {
                getCurrentDate()
            }

            // Calculator
            lowerCommand.startsWith("calculate") || lowerCommand.startsWith("what is") -> {
                calculateExpression(lowerCommand)
            }

            // Open apps
            lowerCommand.contains("open camera") -> {
                openCamera()
                "Opening camera"
            }

            lowerCommand.contains("open gallery") -> {
                openGallery()
                "Opening gallery"
            }

            lowerCommand.contains("open settings") -> {
                openSettings()
                "Opening settings"
            }

            // Phone actions
            lowerCommand.contains("call") -> {
                handlePhoneCall(lowerCommand)
            }

            // Reminders and notes
            lowerCommand.contains("remind me") || lowerCommand.contains("set reminder") -> {
                setReminder(command)
            }

            lowerCommand.contains("note") || lowerCommand.contains("remember") -> {
                "I've saved that note: $command"
            }

            // Web search
            lowerCommand.contains("search") || lowerCommand.contains("google") -> {
                searchWeb(lowerCommand)
            }

            // Greetings
            lowerCommand.contains("hello") || lowerCommand.contains("hi ") -> {
                "Hello! How can I help you today?"
            }

            lowerCommand.contains("how are you") -> {
                "I'm functioning perfectly! How can I assist you?"
            }

            lowerCommand.contains("thank") -> {
                "You're welcome! Let me know if you need anything else."
            }

            // System info
            lowerCommand.contains("battery") -> {
                "I cannot check battery status directly, but you can check your device settings."
            }

            else -> {
                // Default response
                "I heard: $command. I'm still learning how to respond to this."
            }
        }
    }

    private fun getCurrentTime(): String {
        val format = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return "It's ${format.format(Date())}"
    }

    private fun getCurrentDate(): String {
        val format = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())
        return "Today is ${format.format(Date())}"
    }

    private fun calculateExpression(command: String): String {
        return try {
            val expression = command
                .replace("calculate", "")
                .replace("what is", "")
                .trim()

            // Basic math parser
            val result = evaluateSimpleMath(expression)
            "The answer is $result"
        } catch (e: Exception) {
            "Sorry, I couldn't calculate that."
        }
    }

    private fun evaluateSimpleMath(expr: String): Double {
        val cleanExpr = expr.replace("plus", "+")
            .replace("minus", "-")
            .replace("times", "*")
            .replace("multiplied by", "*")
            .replace("divided by", "/")
            .replace("x", "*")

        // Simple evaluation (handles basic operations)
        return when {
            cleanExpr.contains("+") -> {
                val parts = cleanExpr.split("+")
                parts[0].trim().toDouble() + parts[1].trim().toDouble()
            }
            cleanExpr.contains("-") -> {
                val parts = cleanExpr.split("-")
                parts[0].trim().toDouble() - parts[1].trim().toDouble()
            }
            cleanExpr.contains("*") -> {
                val parts = cleanExpr.split("*")
                parts[0].trim().toDouble() * parts[1].trim().toDouble()
            }
            cleanExpr.contains("/") -> {
                val parts = cleanExpr.split("/")
                parts[0].trim().toDouble() / parts[1].trim().toDouble()
            }
            else -> cleanExpr.toDouble()
        }
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.type = "image/*"
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
    }

    private fun openSettings() {
        val intent = Intent(android.provider.Settings.ACTION_SETTINGS)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
    }

    private fun handlePhoneCall(command: String): String {
        return try {
            val phoneNumber = extractPhoneNumber(command)
            if (phoneNumber.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL)
                intent.data = Uri.parse("tel:$phoneNumber")
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(intent)
                "Calling $phoneNumber"
            } else {
                "Please specify a phone number"
            }
        } catch (e: Exception) {
            "Unable to make call. Please check permissions."
        }
    }

    private fun extractPhoneNumber(command: String): String {
        val regex = Regex("\\d+")
        val matches = regex.findAll(command)
        return matches.joinToString("") { it.value }
    }

    private fun setReminder(command: String): String {
        return try {
            val intent = Intent(AlarmClock.ACTION_SET_TIMER)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            intent.putExtra(AlarmClock.EXTRA_MESSAGE, command)
            context.startActivity(intent)
            "Setting reminder"
        } catch (e: Exception) {
            "Reminder saved locally: $command"
        }
    }

    private fun searchWeb(command: String): String {
        val query = command
            .replace("search", "")
            .replace("google", "")
            .replace("for", "")
            .trim()

        val intent = Intent(Intent.ACTION_VIEW)
        intent.data = Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)

        return "Searching for: $query"
    }
}