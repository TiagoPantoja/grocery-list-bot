package com.example.demo.infrastructure.telegram

import com.example.demo.core.usecase.AddItemUseCase
import com.example.demo.core.usecase.ClearShoppingListUseCase
import com.example.demo.core.usecase.GetShoppingListUseCase
import com.example.demo.core.usecase.MarkAsPurchasedUseCase
import com.example.demo.core.usecase.RemoveItemUseCase
import com.example.demo.core.usecase.SplitBillUseCase

import org.telegram.telegrambots.meta.api.objects.Update
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.telegram.telegrambots.bots.DefaultBotOptions
import org.telegram.telegrambots.bots.TelegramLongPollingBot
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton

@Component
class ShoppingBot(
    private val addItemUseCase: AddItemUseCase,
    private val markAsPurchasedUseCase: MarkAsPurchasedUseCase,
    private val splitBillUseCase: SplitBillUseCase,
    private val getShoppingListUseCase: GetShoppingListUseCase,
    private val clearShoppingListUseCase: ClearShoppingListUseCase,
    private val removeItemUseCase: RemoveItemUseCase,
    @Value("\${telegram.bot.token}") private val botToken: String,
    @Value("\${telegram.bot.username}") private val botUsername: String
) : TelegramLongPollingBot(DefaultBotOptions(), botToken) {

    override fun getBotUsername(): String = botUsername

    override fun onUpdateReceived(update: Update) {
        if (update.hasCallbackQuery()) {
            processCallbackQuery(update)
            return
        }

        val message = update.message ?: return
        if (!message.hasText()) return

        val text = message.text
        println("📩 Chegou mensagem: $text")
        val chatId = message.chatId.toString()

        when {
            text.startsWith("/add") -> processAddCommand(chatId, text)
            text.startsWith("/comprado") -> processPurchasedCommand(chatId, text)
            text.startsWith("/lista") -> processListCommand(chatId)
            text.startsWith("/fechar") -> processSplitCommand(chatId, text)
            text.startsWith("/help") -> sendText(chatId, getHelpMessage())
            text.startsWith("/limpar") -> processClearCommand(chatId)
            text.startsWith("/remover") -> processRemoveCommand(chatId, text)
        }
    }

    private fun processCallbackQuery(update: Update) {
        val callbackData = update.callbackQuery.data
        val chatId = update.callbackQuery.message.chatId.toString()
        val callbackQueryId = update.callbackQuery.id

        if (callbackData.startsWith("buy_")) {
            val itemName = callbackData.removePrefix("buy_")

            try {
                markAsPurchasedUseCase.execute(chatId, itemName, java.math.BigDecimal.ZERO)

                execute(org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery(callbackQueryId).apply {
                    text = "$itemName no carrinho! 🛒"
                })

                sendText(chatId, "💰 *${itemName}* marcado como comprado!")
                processListCommand(chatId)

            } catch (e: Exception) {
                sendText(chatId, "❌ Erro ao marcar item: ${e.message}")
            }
        }
    }

    private fun processAddCommand(chatId: String, text: String) {
        val content = text.removePrefix("/add").trim()
        val parts = content.split(" ")

        if (parts.size < 2) {
            return sendText(chatId, "⚠️ Use: /add [nome do item] [qtd]\nEx: /add Arroz Tio João 5kg")
        }

        val quantity = parts.last()

        val itemName = parts.dropLast(1).joinToString(" ")

        try {
            addItemUseCase.execute(chatId, itemName, quantity)
            sendText(chatId, "✅ *${itemName}* ($quantity) adicionado à lista.")
        } catch (e: Exception) {
            sendText(chatId, "❌ Erro ao adicionar: ${e.message}")
        }
    }

    private fun processPurchasedCommand(chatId: String, text: String) {
        val content = text.removePrefix("/comprado").trim()
        val parts = content.split(" ")

        if (parts.size < 2) return sendText(chatId, "⚠️ Use: /comprado [item] [valor]")

        val priceString = parts.last().replace(",", ".")
        val price = priceString.toBigDecimalOrNull() ?: java.math.BigDecimal.ZERO
        val itemName = parts.dropLast(1).joinToString(" ")

        try {
            markAsPurchasedUseCase.execute(chatId, itemName, price)
            sendText(chatId, "💰 Comprado: *${itemName}* por R$ $price")
        } catch (e: Exception) {
            sendText(chatId, "❌ Erro: ${e.message}")
        }
    }

    private fun processListCommand(chatId: String) {
        try {
            val list = getShoppingListUseCase.execute(chatId)

            if (list.items.isEmpty()) {
                return sendText(chatId, "🛒 Sua lista está vazia!")
            }

            val rows = list.items.filter { !it.isPurchased }.map { item ->
                val button = InlineKeyboardButton().apply {
                    text = "✅ ${item.name} (${item.quantity})"
                    callbackData = "buy_${item.name}"
                }
                listOf(button)
            }

            val markup = InlineKeyboardMarkup().apply { keyboard = rows }

            val purchasedItems = list.items.filter { it.isPurchased }
            val purchasedReport = if (purchasedItems.isNotEmpty()) {
                "\n\n💰 *Já no carrinho:*\n" + purchasedItems.joinToString("\n") {
                    "✅ ~${it.name}~"
                }
            } else ""

            val messageText = "🛒 *ITENS PENDENTES:*$purchasedReport"

            val message = SendMessage(chatId, messageText).apply {
                if (rows.isNotEmpty()) {
                    replyMarkup = markup
                }
                enableMarkdown(true)
            }

            execute(message)
        } catch (e: Exception) {
            println("Erro ao listar: ${e.message}")
            sendText(chatId, "❌ Erro ao buscar lista: ${e.message}")
        }
    }

    private fun processSplitCommand(chatId: String, text: String) {
        val people = text.split(" ").getOrNull(1)?.toIntOrNull() ?: 1
        try {
            val res = splitBillUseCase.execute(chatId, people)
            sendText(chatId, """
                📊 *FECHAMENTO*
                Total: R$ ${res.total}
                Pessoas: $people
                💸 *Cada um: R$ ${res.perPerson}*
            """.trimIndent())
        } catch (e: Exception) {
            sendText(chatId, "❌ ${e.message}")
        }
    }

    private fun processRemoveCommand(chatId: String, text: String) {
        val itemName = text.removePrefix("/remover").trim()

        if (itemName.isEmpty()) {
            return sendText(chatId, "⚠️ Use: /remover [nome do item]\nEx: /remover Arroz Tio João")
        }

        try {
            removeItemUseCase.execute(chatId, itemName)
            sendText(chatId, "🗑️ Item *${itemName}* removido com sucesso!")
        } catch (e: Exception) {
            sendText(chatId, "❌ ${e.message}")
        }
    }

    private fun getHelpMessage() = """
    🛒 *Lista de Compras Família*
    
    🚀 *Comandos disponíveis:*
    /add [item] [qtd] - Adiciona item (Ex: /add Arroz Tio João 5kg)
    /comprado [item] [valor] - Marca como comprado e define o preço
    /lista - Mostra o que ainda falta comprar
    /remover [item] - Remove um item específico da lista
    /fechar [pessoas] - Soma os comprados e divide o valor
    /limpar - Apaga toda a lista para começar do zero
    /help - Mostra este menu
    """.trimIndent()

    private fun sendText(chatId: String, text: String) {
        val message = SendMessage(chatId, text)
        message.enableMarkdown(true)
        try {
            execute(message)
        } catch (e: Exception) {
            println("Erro ao enviar mensagem: ${e.message}")
            execute(SendMessage(chatId, text))
        }
    }

    private fun processClearCommand(chatId: String) {
        try {
            clearShoppingListUseCase.execute(chatId)
            sendText(chatId, "♻️ *Lista limpa!* Pronta para uma nova compra.")
        } catch (e: Exception) {
            sendText(chatId, "❌ Erro ao limpar lista: ${e.message}")
        }
    }
}