package ru.yandex.praktikumchatapp.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.yandex.praktikumchatapp.data.ChatRepository

class ChatViewModel(
    val isWithReplies: Boolean = true
) : ViewModel() {

    private val repository = ChatRepository()

    private val _chatState = MutableStateFlow(ChatState(emptyList() , true))
    val chatState = _chatState.asStateFlow()

    // TODO Задание 3: добавьте состояние shouldShowKeyboard

    // TODO Задание 4: замените messages и shouldShowKeyboard на state

    init {
        viewModelScope.launch {
            while (isWithReplies) {
                repository.getReplyMessage().collect { response ->
                    val currentMessages = _chatState.value.messages
                    val message = currentMessages + Message.OtherMessage(response)

                    _chatState.update {  ChatState(message, message.size == 1) }
                }
            }
        }
    }

    fun sendMyMessage(messageText: String) {
        val currentMessages = _chatState.value.messages
        val messages = currentMessages + Message.MyMessage(messageText)
        _chatState.value = _chatState.value.copy(messages = messages)
    }
}

data class ChatState(val messages: List<Message> , val shouldShowKeyboard: Boolean)