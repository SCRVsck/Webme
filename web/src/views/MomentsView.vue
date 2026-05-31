<script setup lang="ts">
import { ref, onMounted } from "vue"
import api from "../services/api"
import { useMomentsStore } from "../stores/moments"
import { useAuthStore } from "../stores/auth"
import { AkAvatar } from "../design-system"
import gsap from "gsap"

const momentsStore = useMomentsStore()
const auth = useAuthStore()
const composerContent = ref("")
const composerLoading = ref(false)
const feedLoading = ref(false)
const feedRef = ref<HTMLElement | null>(null)
const commentInputs = ref<Record<number, string>>({})
const commentLoading = ref<Record<number, boolean>>({})
const expandedComments = ref<Record<number, boolean>>({})
const momentComments = ref<Record<number, any[]>>({})
const commentsLoading = ref<Record<number, boolean>>({})

onMounted(async () => {
  await loadFeed()
})

async function loadFeed() {
  if (feedLoading.value || !momentsStore.hasMore) return
  feedLoading.value = true
  try {
    const params: Record<string, any> = { limit: 20 }
    if (momentsStore.cursor) params.cursor = momentsStore.cursor
    const res = await api.get("/api/moments", { params })
    const raw = res.data?.items || res.data || []
    const items = raw.map((item: any) => ({
      ...item,
      images: item.images || [],
      likeCount: item.likeCount ?? 0,
      commentCount: item.commentCount ?? 0,
      isLiked: item.isLiked ?? false,
    }))
    if (momentsStore.cursor) {
      momentsStore.appendFeed(items)
    } else {
      momentsStore.setFeed(items)
    }
    momentsStore.cursor = res.data?.cursor || ""
    // Backend returns flat array without cursor, so stop after first load
    momentsStore.hasMore = !!res.data?.cursor && items.length >= 20
  } catch (e) {
    console.error("Failed to load moments:", e)
  } finally {
    feedLoading.value = false
    // Animate moment cards after load
    setTimeout(() => {
      gsap.from('.moment-card', {
        rotateX: 20,
        z: -100,
        opacity: 0,
        transformPerspective: 800,
        transformOrigin: 'center bottom',
        duration: 0.6,
        stagger: 0.1,
        ease: 'power2.out'
      })
    }, 50)
  }
}

async function publishMoment() {
  const text = composerContent.value.trim()
  if (!text) return
  composerLoading.value = true
  try {
    await api.post("/api/moments", { content: text, privacy: "PUBLIC" })
    composerContent.value = ""
    momentsStore.cursor = ""
    momentsStore.hasMore = true
    await loadFeed()
  } catch (e) {
    console.error("Failed to publish moment:", e)
  } finally {
    composerLoading.value = false
  }
}

async function toggleLike(momentId: number) {
  momentsStore.toggleLike(momentId)
  // Bounce animation on like button
  gsap.fromTo('.action-btn.liked .action-icon', { scale: 0.5 }, { scale: 1, duration: 0.4, ease: 'elastic.out(1, 0.3)' })
  try {
    await api.post("/api/moments/" + momentId + "/like")
  } catch (e) {
    console.error("Like failed:", e)
    momentsStore.toggleLike(momentId)
  }
}

function formatDate(dateStr: string) {
  const d = new Date(dateStr)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  if (diff < 60000) return "刚刚"
  if (diff < 3600000) return Math.floor(diff / 60000) + "分钟前"
  if (diff < 86400000) return Math.floor(diff / 3600000) + "小时前"
  return d.toLocaleDateString()
}

async function submitComment(momentId: number) {
  const text = (commentInputs.value[momentId] || "").trim()
  if (!text) return
  commentLoading.value[momentId] = true
  try {
    await api.post(`/api/moments/${momentId}/comments`, { content: text })
    commentInputs.value[momentId] = ""
    // Refresh comment list and count
    await loadComments(momentId)
    // Update comment count in feed
    const m = momentsStore.feed.find(item => item.id === momentId)
    if (m) m.commentCount = (m.commentCount || 0) + 1
  } catch (e) {
    console.error("Comment failed:", e)
  } finally {
    commentLoading.value[momentId] = false
  }
}

async function loadComments(momentId: number) {
  commentsLoading.value[momentId] = true
  try {
    const res = await api.get(`/api/moments/${momentId}/comments`)
    momentComments.value[momentId] = res.data || []
  } catch (e) {
    console.error("Load comments failed:", e)
  } finally {
    commentsLoading.value[momentId] = false
  }
}

function toggleComments(momentId: number) {
  expandedComments.value[momentId] = !expandedComments.value[momentId]
  if (expandedComments.value[momentId] && !momentComments.value[momentId]) {
    loadComments(momentId)
  }
}

function onScroll(e: Event) {
  const el = e.target as HTMLElement
  if (el.scrollHeight - el.scrollTop - el.clientHeight < 200) {
    loadFeed()
  }
}
</script>

<template>
  <div class="moments-view">
    <div class="moments-header glass-panel">
      <h2>朋友圈</h2>
    </div>
    <div class="moments-content" @scroll="onScroll">
      <!-- Composer -->
      <div class="moment-composer glass-panel">
        <div class="composer-top">
          <AkAvatar :name="auth.username" size="sm" />
          <textarea
            v-model="composerContent"
            class="composer-input"
            placeholder="分享你的动态..."
            rows="2"
          />
        </div>
        <div class="composer-actions">
          <button
            class="post-btn"
            :disabled="!composerContent.trim() || composerLoading"
            @click="publishMoment"
          >
            {{ composerLoading ? "发布中..." : "发布" }}
          </button>
        </div>
      </div>

      <!-- Feed -->
      <div v-if="momentsStore.feed.length === 0 && !feedLoading" class="empty-state">
        <p>暂无动态</p>
        <p class="sub">发布你的第一条动态</p>
      </div>

      <div v-for="moment in momentsStore.feed" :key="moment.id" class="moment-card glass-panel">
        <div class="card-header">
          <AkAvatar :name="moment.username" :src="moment.avatarUrl" size="md" />
          <div class="card-user-info">
            <span class="card-username">{{ moment.username }}</span>
            <span class="card-time">{{ formatDate(moment.createdAt) }}</span>
          </div>
        </div>
        <div class="card-content">
          <p>{{ moment.content }}</p>
          <div v-if="moment.images.length > 0" class="card-images">
            <img v-for="(img, idx) in moment.images" :key="idx" :src="img" class="card-image" alt="动态图片" />
          </div>
        </div>
        <div class="card-actions">
          <button class="action-btn" :class="{ liked: moment.isLiked }" @click="toggleLike(moment.id)">
            <span class="action-icon">{{ moment.isLiked ? '❤️' : '♡' }}</span>
            <span>{{ moment.likeCount || '' }}</span>
          </button>
          <button class="action-btn" @click="toggleComments(moment.id)">
            <span class="action-icon">💬</span>
            <span>{{ moment.commentCount || '' }}</span>
          </button>
        </div>
        <!-- Comments section -->
        <div v-if="expandedComments[moment.id]" class="comments-section">
          <div v-if="commentsLoading[moment.id]" class="comments-loading">加载评论中...</div>
          <div v-else>
            <div v-for="c in (momentComments[moment.id] || [])" :key="c.id" class="comment-item">
              <span class="comment-user">{{ c.username || '用户' }}</span>
              <span class="comment-text">{{ c.content }}</span>
            </div>
            <div v-if="(momentComments[moment.id] || []).length === 0" class="comments-empty">暂无评论</div>
          </div>
          <div class="comment-input-row">
            <input
              v-model="commentInputs[moment.id]"
              class="comment-input"
              placeholder="写评论..."
              @keydown.enter="submitComment(moment.id)"
            />
            <button
              class="comment-submit"
              :disabled="!(commentInputs[moment.id] || '').trim() || commentLoading[moment.id]"
              @click="submitComment(moment.id)"
            >发送</button>
          </div>
        </div>
      </div>

      <div v-if="feedLoading" class="loading-state">加载中...</div>
    </div>
  </div>
</template>

<style scoped>
.moments-view {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.moments-header {
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-color);
  background: var(--bg-secondary);
}
.moments-header h2 {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}
.moments-content {
  flex: 1;
  overflow-y: auto;
  padding: 20px 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.moment-composer {
  padding: 16px;
  border-radius: 10px;
  margin-bottom: 8px;
}
.composer-top {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}
.composer-input {
  flex: 1;
  resize: none;
  background: var(--bg-input);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  padding: 8px 12px;
  color: var(--text-primary);
  font-size: 14px;
  font-family: var(--font-family);
  line-height: 1.5;
  min-height: 44px;
}
.composer-input:focus {
  outline: none;
  border-color: var(--accent-cyan);
  box-shadow: 0 0 0 3px rgba(0, 240, 255, 0.08);
}
.composer-input::placeholder {
  color: var(--text-muted);
}
.composer-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
}
.post-btn {
  padding: 8px 24px;
  background: var(--accent-cyan);
  color: var(--bg-primary);
  border: none;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  font-family: var(--font-family);
  cursor: pointer;
  transition: opacity 0.2s;
}
.post-btn:disabled {
  opacity: 0.4;
  cursor: default;
}
.post-btn:not(:disabled):hover {
  opacity: 0.85;
}
.moment-card {
  padding: 16px;
  border-radius: 10px;
}
.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
.card-user-info {
  display: flex;
  flex-direction: column;
}
.card-username {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}
.card-time {
  font-size: 11px;
  color: var(--text-muted);
}
.card-content p {
  font-size: 14px;
  line-height: 1.6;
  color: var(--text-primary);
  margin-bottom: 12px;
}
.card-images {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 8px;
  margin-bottom: 12px;
}
.card-image {
  width: 100%;
  height: 120px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid var(--border-color);
}
.card-actions {
  display: flex;
  gap: 16px;
  padding-top: 8px;
  border-top: 1px solid var(--border-color);
}
.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  background: transparent;
  border: none;
  color: var(--text-muted);
  font-size: 13px;
  font-family: var(--font-family);
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: all 0.15s;
}
.action-btn:hover {
  background: var(--surface-hover);
  color: var(--text-primary);
}
.action-btn.liked {
  color: var(--color-error);
}
.action-icon {
  font-size: 16px;
}
.empty-state {
  text-align: center;
  padding: 48px;
  color: var(--text-secondary);
}
.empty-state .sub {
  font-size: 13px;
  color: var(--text-muted);
  margin-top: 4px;
}
.loading-state {
  text-align: center;
  padding: 20px;
  font-size: 13px;
  color: var(--text-muted);
}
.comments-section {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid var(--border-color);
}
.comment-item {
  display: flex;
  gap: 6px;
  padding: 4px 0;
  font-size: 13px;
}
.comment-user {
  font-weight: 600;
  color: var(--accent-cyan);
  flex-shrink: 0;
}
.comment-text {
  color: var(--text-primary);
}
.comments-empty {
  font-size: 12px;
  color: var(--text-muted);
  padding: 4px 0;
}
.comments-loading {
  font-size: 12px;
  color: var(--text-muted);
  padding: 4px 0;
}
.comment-input-row {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}
.comment-input {
  flex: 1;
  background: var(--bg-input);
  border: 1px solid var(--border-color);
  border-radius: 6px;
  padding: 6px 10px;
  color: var(--text-primary);
  font-size: 13px;
  font-family: var(--font-family);
}
.comment-input:focus {
  outline: none;
  border-color: var(--accent-cyan);
}
.comment-input::placeholder {
  color: var(--text-muted);
}
.comment-submit {
  padding: 6px 14px;
  background: var(--accent-cyan);
  color: var(--bg-primary);
  border: none;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  font-family: var(--font-family);
  cursor: pointer;
}
.comment-submit:disabled {
  opacity: 0.4;
  cursor: default;
}
</style>
