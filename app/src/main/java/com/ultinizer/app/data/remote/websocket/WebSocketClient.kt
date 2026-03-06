package com.ultinizer.app.data.remote.websocket

import com.ultinizer.app.BuildConfig
import com.ultinizer.app.data.storage.TokenStorage
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.json.JSONObject
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

sealed interface SocketEvent {
    data class TaskCreated(val payload: JSONObject) : SocketEvent
    data class TaskUpdated(val payload: JSONObject) : SocketEvent
    data class TaskDeleted(val payload: JSONObject) : SocketEvent
    data class CommentCreated(val payload: JSONObject) : SocketEvent
    data class CommentDeleted(val payload: JSONObject) : SocketEvent
    data class NotificationNew(val payload: JSONObject) : SocketEvent
    data class MemberOnline(val payload: JSONObject) : SocketEvent
    data class MemberOffline(val payload: JSONObject) : SocketEvent
}

@Singleton
class WebSocketClient @Inject constructor(
    private val tokenStorage: TokenStorage,
) {
    private var socket: Socket? = null

    private val _events = MutableSharedFlow<SocketEvent>(extraBufferCapacity = 64)
    val events: SharedFlow<SocketEvent> = _events.asSharedFlow()

    fun connect() {
        val token = tokenStorage.accessToken ?: return

        try {
            val options = IO.Options().apply {
                auth = mapOf("token" to token)
                transports = arrayOf("websocket")
                reconnection = true
                reconnectionDelay = 1000
                reconnectionDelayMax = 30000
            }

            socket = IO.socket(BuildConfig.API_BASE_URL, options).apply {
                on(Socket.EVENT_CONNECT) {
                    Timber.d("Socket connected")
                }
                on(Socket.EVENT_DISCONNECT) {
                    Timber.d("Socket disconnected")
                }
                on(Socket.EVENT_CONNECT_ERROR) { args ->
                    Timber.e("Socket connection error: ${args.firstOrNull()}")
                }

                on("task:created") { args ->
                    (args.firstOrNull() as? JSONObject)?.let {
                        _events.tryEmit(SocketEvent.TaskCreated(it))
                    }
                }
                on("task:updated") { args ->
                    (args.firstOrNull() as? JSONObject)?.let {
                        _events.tryEmit(SocketEvent.TaskUpdated(it))
                    }
                }
                on("task:deleted") { args ->
                    (args.firstOrNull() as? JSONObject)?.let {
                        _events.tryEmit(SocketEvent.TaskDeleted(it))
                    }
                }
                on("comment:created") { args ->
                    (args.firstOrNull() as? JSONObject)?.let {
                        _events.tryEmit(SocketEvent.CommentCreated(it))
                    }
                }
                on("comment:deleted") { args ->
                    (args.firstOrNull() as? JSONObject)?.let {
                        _events.tryEmit(SocketEvent.CommentDeleted(it))
                    }
                }
                on("notification:new") { args ->
                    (args.firstOrNull() as? JSONObject)?.let {
                        _events.tryEmit(SocketEvent.NotificationNew(it))
                    }
                }
                on("member:online") { args ->
                    (args.firstOrNull() as? JSONObject)?.let {
                        _events.tryEmit(SocketEvent.MemberOnline(it))
                    }
                }
                on("member:offline") { args ->
                    (args.firstOrNull() as? JSONObject)?.let {
                        _events.tryEmit(SocketEvent.MemberOffline(it))
                    }
                }

                connect()
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to connect socket")
        }
    }

    fun disconnect() {
        socket?.disconnect()
        socket?.off()
        socket = null
    }

    val isConnected: Boolean get() = socket?.connected() == true
}
