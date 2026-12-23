import { useQuery } from '@tanstack/react-query'

import { getDashboardSummary } from '../api/dashboardService'

export function useDashboard() {

    return useQuery({

        queryKey: ['admin', 'dashboard', 'summary'],

        queryFn: ({ signal }) => getDashboardSummary(signal),

        staleTime: 30_000,

        refetchInterval: 60_000,

        refetchOnWindowFocus: true,

        retry: false

    })
}