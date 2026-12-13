import { createDiscreteApi } from 'naive-ui'

const { message, notification, dialog } = createDiscreteApi(['message', 'notification', 'dialog'], {
  messageProviderProps: { placement: 'top-right', max: 3, duration: 2500 },
})

export { message, notification, dialog }
