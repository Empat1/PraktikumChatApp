import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import ru.yandex.praktikumchatapp.presentation.ChatViewModel
import ru.yandex.praktikumchatapp.presentation.Message

@ExperimentalCoroutinesApi
class ChatViewModelTest {

    private var testDispatcher: TestDispatcher = StandardTestDispatcher()

    private lateinit var viewModel: ChatViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = ChatViewModel(isWithReplies = false)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `send message should update state with MyMessage`() = runTest {
        val message = "TestMessage"
        viewModel.sendMyMessage(message)

        advanceUntilIdle()
        val expectMessage = viewModel.chatState.value.messages[0]
        assertEquals(message, (expectMessage as Message.MyMessage).text)
    }

    @Test
    fun testReceiveMessage_concurrentMessages() = runTest {
        val messagesToSend = (1..100)
            .map { Message.MyMessage("Message $it") }


        val jobs = ArrayList<Job>()
        messagesToSend.forEach { message ->
            launch {
                viewModel.sendMyMessage(message.text)
            }.let {
                jobs.add(it)
            }
        }

        jobs.joinAll()

        val actualMessages = viewModel.chatState.value.messages
        assertEquals(actualMessages.size, 100)
        assert(actualMessages.containsAll(messagesToSend))
    }
}