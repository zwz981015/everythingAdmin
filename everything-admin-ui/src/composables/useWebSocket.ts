import { ref, onUnmounted } from 'vue'
import SockJS from 'sockjs-client'
import { Client, type IMessage, type StompSubscription } from '@stomp/stompjs'
import { useUserStore } from '@/stores/user'

const WS_URL = `${location.protocol}//${location.host}/ws`

export function useWebSocket() {
  const connected = ref(false)
  const userStore = useUserStore()
  let client: Client | null = null
  let subscription: StompSubscription | null = null

  const connect = (onMessage: (msg: IMessage) => void) => {
    if (client?.active) return

    client = new Client({
      webSocketFactory: () => new SockJS(WS_URL),
      connectHeaders: {
        Authorization: `Bearer ${userStore.token}`
      },
      reconnectDelay: 5000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      onConnect: () => {
        connected.value = true
        subscription = client!.subscribe(
          '/user/queue/notifications',
          onMessage
        )
      },
      onDisconnect: () => {
        connected.value = false
      },
      onStompError: () => {
        connected.value = false
      }
    })

    client.activate()
  }

  const disconnect = () => {
    subscription?.unsubscribe()
    subscription = null
    client?.deactivate()
    client = null
    connected.value = false
  }

  onUnmounted(() => {
    disconnect()
  })

  return { connected, connect, disconnect }
}
