import api from './axios'

import type {
    Notification,
    UnreadCountResponse,
    MarkAllReadResponse
} from '../types/notification'

export async function getNotifications(
    signal?: AbortSignal
): Promise<Notification[]> {

    const response = await api.get<Notification[]>(
        '/notifications',
        { signal }
    )

    return response.data
}

export async function getUnreadCount(
    signal?: AbortSignal
): Promise<UnreadCountResponse> {

    const response = await api.get<UnreadCountResponse>(
        '/notifications/unread-count',
        { signal }
    )

    return response.data
}

export async function markNotificationAsRead(
    id: number
): Promise<Notification> {

    const response = await api.patch<Notification>(
        `/notifications/${id}/read`
    )

    return response.data
}

export async function markAllNotificationsAsRead():
    Promise<MarkAllReadResponse> {

    const response = await api.patch<MarkAllReadResponse>(
        '/notifications/read-all'
    )

    return response.data
}