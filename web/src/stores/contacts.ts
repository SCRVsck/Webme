import { defineStore } from "pinia"
import { ref } from "vue"

export interface FriendItem { id: number; username: string; avatarUrl?: string; bio?: string; statusMessage?: string; isOnline: boolean }
export interface GroupItem { id: number; name: string; avatarUrl?: string; memberCount: number; description?: string }

export const useContactsStore = defineStore("contacts", () => {
  const friends = ref<FriendItem[]>([])
  const groups = ref<GroupItem[]>([])
  function setFriends(list: FriendItem[]) { friends.value = list }
  function setGroups(list: GroupItem[]) { groups.value = list }
  function updateFriendOnline(userId: number, online: boolean) {
    const f = friends.value.find(f => f.id === userId)
    if (f) f.isOnline = online
  }
  return { friends, groups, setFriends, setGroups, updateFriendOnline }
})
