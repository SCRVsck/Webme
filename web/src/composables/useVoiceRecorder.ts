import { ref, onUnmounted } from 'vue'

export function useVoiceRecorder() {
  const isRecording = ref(false)
  const duration = ref(0)
  const audioBlob = ref<Blob | null>(null)
  const audioUrl = ref('')
  let mediaRecorder: MediaRecorder | null = null
  let chunks: Blob[] = []
  let timer: ReturnType<typeof setInterval> | null = null

  async function startRecording() {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
      mediaRecorder = new MediaRecorder(stream, { mimeType: 'audio/webm' })
      chunks = []
      duration.value = 0
      mediaRecorder.ondataavailable = (e) => { if (e.data.size > 0) chunks.push(e.data) }
      mediaRecorder.onstop = () => {
        audioBlob.value = new Blob(chunks, { type: 'audio/webm' })
        audioUrl.value = URL.createObjectURL(audioBlob.value)
        stream.getTracks().forEach(t => t.stop())
      }
      mediaRecorder.start(100)
      isRecording.value = true
      timer = setInterval(() => { duration.value++ }, 1000)
    } catch (e) { console.error('Failed to start recording:', e) }
  }

  function stopRecording() {
    if (mediaRecorder && mediaRecorder.state !== 'inactive') mediaRecorder.stop()
    isRecording.value = false
    if (timer) { clearInterval(timer); timer = null }
  }

  function cancelRecording() {
    stopRecording()
    audioBlob.value = null; audioUrl.value = ''; duration.value = 0
  }

  function formatDuration(s: number): string {
    return Math.floor(s / 60).toString().padStart(2, '0') + ':' + (s % 60).toString().padStart(2, '0')
  }

  onUnmounted(() => { cancelRecording() })
  return { isRecording, duration, audioBlob, audioUrl, startRecording, stopRecording, cancelRecording, formatDuration }
}
