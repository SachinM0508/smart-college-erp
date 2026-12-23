import api from './axios'

import type {
    DashboardSummary,
    UpcomingEvent,
    TimetableEntry
} from '../types/dashboard'


// Dashboard Summary

export const getDashboardSummary = async (
    signal?: AbortSignal
): Promise<DashboardSummary> => {

    const response = await api.get<DashboardSummary>(
        '/admin/dashboard/summary',
        { signal }
    )

    return response.data
}


// Published Events

export const getPublishedEvents = async (
    signal?: AbortSignal
): Promise<UpcomingEvent[]> => {

    const response = await api.get<UpcomingEvent[]>(
        '/events/status/PUBLISHED',
        { signal }
    )

    return response.data
}


// Daily Timetable

export const getTimetableByDay = async (
    day: string,
    signal?: AbortSignal
): Promise<TimetableEntry[]> => {

    const response = await api.get<TimetableEntry[]>(
        `/timetables/day/${day}`,
        { signal }
    )

    return response.data
}