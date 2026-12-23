
import {
    GraduationCap,
    Users,
    Building2,
    ClipboardCheck,
    IndianRupee,
    CalendarDays,
    UserPlus,
    Wallet,
    FileText,
    CalendarPlus,
    ChevronRight,
    Zap,
    Clock,
    ChartPie,
    ArrowUpRight,
    RefreshCw,
    AlertCircle
} from 'lucide-react'

import type { LucideIcon } from 'lucide-react'
import type { ReactNode } from 'react'

import { Link } from 'react-router-dom'

import StatCard from '../../components/StatCard'
import CampusInfo from '../../components/CampusInfo'

import { useDashboard } from '../../hooks/useDashboard'

import UpcomingEvents from '../../components/UpcomingEvents'

import TodayTimetable from '../../components/TodayTimetable'


// Currency Formatter

function formatCurrency(value: number | null | undefined) {

    if (value == null) return '—'

    return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
        maximumFractionDigits: 2,
        minimumFractionDigits: 0
    }).format(value)
}


// Quick Actions

const quickActions = [

    {
        title: 'Manage Students',
        icon: UserPlus,
        color: '#818cf8',
        path: '/admin/students'
    },

    {
        title: 'Manage Faculty',
        icon: Users,
        color: '#4ade80',
        path: '/admin/faculty'
    },

    {
        title: 'Manage Fees',
        icon: Wallet,
        color: '#fbbf24',
        path: '/admin/fees'
    },

    {
        title: 'Examinations',
        icon: FileText,
        color: '#fb923c',
        path: '/admin/examinations'
    },

    {
        title: 'College Events',
        icon: CalendarPlus,
        color: '#c084fc',
        path: '/admin/events'
    }

]


// Dashboard Panel

interface DashboardPanelProps {

    title: string
    icon: LucideIcon
    iconColor: string
    link: string
    linkText: string
    children: ReactNode

}

function DashboardPanel({

                            title,
                            icon: Icon,
                            iconColor,
                            link,
                            linkText,
                            children

                        }: DashboardPanelProps) {

    return (

        <section className="erp-glass rounded-xl p-4">

            <div className="flex flex-wrap items-center
                            justify-between gap-2">

                <div className="flex items-center gap-2">

                    <Icon
                        size={19}
                        style={{ color: iconColor }}
                    />

                    <h3 className="text-sm font-semibold
                                   text-white">

                        {title}

                    </h3>

                </div>

                <Link
                    to={link}
                    className="flex items-center gap-1
                               text-[11px] font-medium
                               text-indigo-300
                               hover:text-white"
                >

                    {linkText}

                    <ArrowUpRight size={12} />

                </Link>

            </div>

            <div className="mt-4">

                {children}

            </div>

        </section>

    )

}


// Main Dashboard

function AdminDashboard() {

    const {

        data,
        isPending,
        isError,
        isFetching,
        refetch

    } = useDashboard()


    // Attendance

    const attendance = data?.attendanceToday ?? null

    const presentToday = data?.presentToday ?? null

    const absentToday = data?.absentToday ?? null

    const attendanceGradient = attendance === null

        ? '#334155'

        : `conic-gradient(
            #22c55e 0% ${attendance}%,
            #ef4444 ${attendance}% 100%
        )`


    // Fee Collection Rate

    const collectionRate =

        data?.totalFees != null &&
        data.totalFees > 0 &&
        data.collectedFees != null

            ? (data.collectedFees / data.totalFees) * 100

            : null


    // Real Dashboard Statistics

    const statistics = [

        {
            title: 'Total Students',
            value: data?.totalStudents ?? null,
            icon: GraduationCap,
            color: '#4338ca',
            description: 'Registered students'
        },

        {
            title: 'Total Faculty',
            value: data?.totalFaculty ?? null,
            icon: Users,
            color: '#15803d',
            description: 'Teaching staff'
        },

        {
            title: 'Departments',
            value: data?.totalDepartments ?? null,
            icon: Building2,
            color: '#ca8a04',
            description: 'Academic departments'
        },

        {
            title: 'Attendance Today',

            value: attendance !== null
                ? `${attendance}%`
                : null,

            icon: ClipboardCheck,
            color: '#0369a1',

            description: attendance !== null
                ? 'Recorded attendance'
                : 'No attendance percentage available'
        },

        {
            title: 'Pending Fees',

            value: data?.pendingFees != null
                ? formatCurrency(data.pendingFees)
                : null,

            icon: IndianRupee,
            color: '#7c3aed',
            description: 'Outstanding fees'
        },

        {
            title: 'College Events',
            value: data?.upcomingEvents ?? null,
            icon: CalendarDays,
            color: '#0d9488',
            description: 'Upcoming events'
        }

    ]


    return (

        <div className="space-y-5">

            {/* Welcome Section */}

            <section className="grid min-h-[320px]
                                grid-cols-1 items-start
                                gap-6 py-3
                                xl:grid-cols-[minmax(0,1fr)_280px]">

                <div className="flex h-full flex-col
                                justify-center rounded-2xl
                                p-4 md:p-6">

                    <div className="max-w-2xl">

                        <p className="text-lg font-medium
                                      text-white drop-shadow-lg">

                            Welcome back,

                        </p>

                        <h1 className="mt-1 text-5xl
                                       font-bold text-white
                                       drop-shadow-xl
                                       md:text-6xl">

                            Admin 👋

                        </h1>

                        <p className="mt-4 text-sm
                                      font-medium leading-relaxed
                                      text-white drop-shadow-lg
                                      md:text-base">

                            Here's what's happening on your
                            campus today.

                        </p>

                        <p className="mt-2 text-xs
                                      text-slate-200
                                      drop-shadow-lg">

                            Basaveshwar Engineering College,
                            Bagalkot

                        </p>

                    </div>

                    <div className="mt-8 max-w-2xl">

                        <CampusInfo />

                    </div>

                </div>


                {/* Floating Quick Actions */}

                <aside className="erp-glass rounded-xl p-4">

                    <div className="flex items-center gap-2
                                    border-b border-white/10
                                    pb-4">

                        <Zap
                            size={19}
                            className="text-amber-400"
                        />

                        <h2 className="text-sm font-bold
                                       text-white">

                            Quick Actions

                        </h2>

                    </div>

                    <div className="mt-2 space-y-1">

                        {quickActions.map((action) => (

                            <Link
                                key={action.title}
                                to={action.path}
                                className="group flex items-center
                                           gap-3 rounded-lg
                                           px-2 py-3
                                           transition-colors
                                           hover:bg-white/10"
                            >

                                <action.icon
                                    size={21}
                                    style={{
                                        color: action.color
                                    }}
                                />

                                <span className="flex-1
                                                 text-sm font-medium
                                                 text-slate-200">

                                    {action.title}

                                </span>

                                <ChevronRight
                                    size={16}
                                    className="text-slate-500
                                               group-hover:text-white"
                                />

                            </Link>

                        ))}

                    </div>

                </aside>

            </section>


            {/* Dashboard Loading State */}

            {isPending && (

                <div role="status"
                     className="erp-glass flex items-center
                                gap-3 rounded-xl p-4
                                text-sm text-slate-300">

                    <RefreshCw
                        size={18}
                        className="animate-spin text-blue-400"
                    />

                    Loading dashboard data...

                </div>

            )}


            {/* Dashboard Error State */}

            {isError && (

                <div role="alert"
                     className="flex flex-wrap items-center
                                justify-between gap-3
                                rounded-xl border
                                border-red-500/30
                                bg-red-500/10 p-4">

                    <div className="flex items-center
                                    gap-3 text-sm
                                    text-red-300">

                        <AlertCircle size={20} />

                        {data
                            ? 'Refresh failed. Showing previously loaded data.'
                            : 'Unable to load dashboard data.'}

                    </div>

                    <button
                        type="button"
                        onClick={() => refetch()}
                        disabled={isFetching}
                        className="flex items-center gap-2
                                   rounded-lg bg-red-500/20
                                   px-3 py-2 text-xs
                                   text-red-200
                                   hover:bg-red-500/30
                                   disabled:opacity-50"
                    >

                        <RefreshCw
                            size={14}
                            className={
                                isFetching
                                    ? 'animate-spin'
                                    : ''
                            }
                        />

                        Retry

                    </button>

                </div>

            )}


            {/* Six Gradient Statistics Cards */}

            <section className="grid grid-cols-2
                                gap-3 md:grid-cols-3
                                2xl:grid-cols-6">

                {statistics.map((stat) => (

                    <StatCard
                        key={stat.title}
                        title={stat.title}
                        value={stat.value}
                        icon={stat.icon}
                        color={stat.color}
                        description={stat.description}
                    />

                ))}

            </section>


            {/* Bottom Dashboard Panels */}

            <section className="grid grid-cols-1
                                gap-3 md:grid-cols-2
                                2xl:grid-cols-4">


                {/* Upcoming Events */}

                <DashboardPanel
                    title="Upcoming Events"
                    icon={CalendarDays}
                    iconColor="#60a5fa"
                    link="/admin/events"
                    linkText="View All"
                >

                    <UpcomingEvents />

                </DashboardPanel>


                {/* Today's Timetable */}

                <DashboardPanel
                    title="Today's Timetable"
                    icon={Clock}
                    iconColor="#a78bfa"
                    link="/admin/timetable"
                    linkText="View Schedule"
                >

                    <TodayTimetable
                        academicYearId={data?.academicYearId ?? null}
                        summaryLoading={isPending}
                    />

                </DashboardPanel>


                {/* Attendance Overview */}

                <DashboardPanel
                    title="Attendance Overview"
                    icon={ChartPie}
                    iconColor="#4ade80"
                    link="/admin/attendance"
                    linkText="View"
                >

                    <div className="flex min-h-44
                                    flex-col items-center
                                    justify-center gap-4">

                        <div
                            className="flex h-32 w-32
                                       items-center justify-center
                                       rounded-full p-[15px]"

                            style={{
                                background: attendanceGradient
                            }}
                        >

                            <div className="flex h-full w-full
                                            flex-col items-center
                                            justify-center
                                            rounded-full
                                            bg-[#102330]">

                                <p className="text-2xl
                                              font-bold
                                              text-white">

                                    {attendance !== null
                                        ? `${attendance}%`
                                        : '—'}

                                </p>

                                <p className="text-[10px]
                                              text-slate-400">

                                    Today

                                </p>

                            </div>

                        </div>


                        {/* Attendance Legend */}

                        <div className="flex flex-wrap
                                        justify-center gap-4">

                            <div className="flex items-center
                                            gap-2">

                                <span className="h-2 w-2
                                                 rounded-full
                                                 bg-green-500" />

                                <span className="text-xs
                                                 text-slate-300">

                                    Present: {presentToday ?? '—'}

                                </span>

                            </div>

                            <div className="flex items-center
                                            gap-2">

                                <span className="h-2 w-2
                                                 rounded-full
                                                 bg-red-500" />

                                <span className="text-xs
                                                 text-slate-300">

                                    Absent: {absentToday ?? '—'}

                                </span>

                            </div>

                        </div>

                        <p className="text-center text-[11px]
                                      text-slate-500">

                            {isPending

                                ? 'Loading attendance...'

                                : !data

                                    ? 'Attendance unavailable'

                                    : data.academicYearId === null

                                        ? 'No valid active academic year'

                                        : attendance === null

                                            ? 'No attendance recorded today'

                                            : 'Based on recorded attendance entries'
                            }

                        </p>

                    </div>

                </DashboardPanel>


                {/* Fee Overview */}

                <DashboardPanel
                    title="Fee Overview"
                    icon={Wallet}
                    iconColor="#fbbf24"
                    link="/admin/fees"
                    linkText="View All"
                >

                    <div className="space-y-3">

                        {[

                            {
                                title: 'Total Fees',
                                color: '#60a5fa',
                                value: data?.totalFees
                            },

                            {
                                title: 'Collected',
                                color: '#4ade80',
                                value: data?.collectedFees
                            },

                            {
                                title: 'Pending',
                                color: '#fbbf24',
                                value: data?.pendingFees
                            }

                        ].map((fee) => (

                            <div
                                key={fee.title}
                                className="flex items-center
                                           justify-between gap-2
                                           rounded-lg border
                                           border-white/5
                                           bg-white/[0.03]
                                           px-3 py-3"
                            >

                                <div className="flex
                                                items-center gap-2">

                                    <IndianRupee
                                        size={16}
                                        style={{
                                            color: fee.color
                                        }}
                                    />

                                    <p className="text-xs
                                                  text-slate-300">

                                        {fee.title}

                                    </p>

                                </div>

                                <p
                                    className="text-sm
                                               font-semibold"

                                    style={{
                                        color: fee.color
                                    }}
                                >

                                    {formatCurrency(fee.value)}

                                </p>

                            </div>

                        ))}


                        {/* Fee Collection Progress */}

                        {collectionRate !== null && (

                            <div className="space-y-2 pt-2">

                                <div className="flex
                                                justify-between
                                                text-xs">

                                    <span className="text-slate-400">

                                        Collection Rate

                                    </span>

                                    <span className="font-semibold
                                                     text-green-400">

                                        {collectionRate.toFixed(1)}%

                                    </span>

                                </div>

                                <div className="h-2
                                                overflow-hidden
                                                rounded-full
                                                bg-slate-700">

                                    <div
                                        className="h-full
                                                   rounded-full
                                                   bg-green-500
                                                   transition-all
                                                   duration-500"

                                        style={{
                                            width: `${Math.min(
                                                100,
                                                Math.max(0, collectionRate)
                                            )}%`
                                        }}
                                    />

                                </div>

                            </div>

                        )}

                        <p className="pt-1 text-center
                                      text-[11px]
                                      text-slate-500">

                            {data?.academicYear

                                ? `Academic Year: ${data.academicYear}`

                                : isPending

                                    ? 'Loading fee data...'

                                    : 'Fee data unavailable'
                            }

                        </p>

                    </div>

                </DashboardPanel>

            </section>


            {/* Footer */}

            <footer className="border-t border-white/10
                               py-4 text-center text-xs
                               text-slate-400">

                © {new Date().getFullYear()}
                {' '}Basaveshwar Engineering College.
                All rights reserved.

            </footer>

        </div>

    )

}

export default AdminDashboard
