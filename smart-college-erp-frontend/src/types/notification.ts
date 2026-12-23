export type NotificationType =
    | 'STUDENT'
    | 'FACULTY'
    | 'EMPLOYEE'
    | 'FEE'
    | 'EVENT'
    | 'ATTENDANCE'
    | 'EXAM'
    | 'TIMETABLE'
    | 'PAYROLL'
    | 'SYSTEM'

export interface Notification {
    id: number
    title: string
    message: string
    type: NotificationType
    referenceId: number | null
    read: boolean
    createdAt: string
    readAt: string | null
}

export interface UnreadCountResponse {
    unreadCount: number
}

export interface MarkAllReadResponse {
    updatedCount: number
}