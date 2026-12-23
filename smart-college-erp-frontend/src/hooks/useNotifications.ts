import {
    useQuery,
    useMutation,
    useQueryClient
} from '@tanstack/react-query'

import { useAuth } from './useAuth'

import {
    getNotifications,
    getUnreadCount,
    markNotificationAsRead,
    markAllNotificationsAsRead
} from '../api/notificationService'

export function useNotifications(isOpen: boolean) {

    const { user } = useAuth()
    const queryClient = useQueryClient()

    const queryKey = [
        'notifications',
        user?.email,
        user?.role
    ]

    const notifications = useQuery({
        queryKey: [...queryKey, 'list'],
        queryFn: ({ signal }) =>
            getNotifications(signal),

        enabled: !!user && isOpen,
        staleTime: 10000,
        refetchInterval: isOpen ? 30000 : false,
        refetchOnWindowFocus: true,
        retry: false
    })

    const unreadCount = useQuery({
        queryKey: [...queryKey, 'unread-count'],
        queryFn: ({ signal }) =>
            getUnreadCount(signal),

        enabled: !!user,
        staleTime: 10000,
        refetchInterval: 30000,
        refetchOnWindowFocus: true,
        retry: false
    })

    const refreshNotifications = async () => {

        await queryClient.invalidateQueries({
            queryKey
        })
    }

    const markAsRead = useMutation({
        mutationFn: markNotificationAsRead,
        onSuccess: refreshNotifications
    })

    const markAllAsRead = useMutation({
        mutationFn: markAllNotificationsAsRead,
        onSuccess: refreshNotifications
    })

    return {
        notifications,
        unreadCount,
        markAsRead,
        markAllAsRead
    }
}