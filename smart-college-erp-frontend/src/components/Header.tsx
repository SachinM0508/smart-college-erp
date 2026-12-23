
import { useState } from 'react'
import { useNotifications } from '../hooks/useNotifications'
import {
    Menu,
    Search,
    Bell,
    CalendarDays,
    ChevronDown,
    ShieldCheck,
    LogOut,
    X
} from 'lucide-react'

import { useNavigate, Link } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'

const modules = [
    { name: 'Dashboard', path: '/admin/dashboard' },
    { name: 'Academics', path: '/admin/academics' },
    { name: 'Students', path: '/admin/students' },
    { name: 'Faculty', path: '/admin/faculty' },
    { name: 'Employees', path: '/admin/employees' },
    { name: 'Attendance', path: '/admin/attendance' },
    { name: 'Examinations', path: '/admin/examinations' },
    { name: 'Fees Management', path: '/admin/fees' },
    { name: 'Timetable', path: '/admin/timetable' },
    { name: 'Events', path: '/admin/events' },
    { name: 'Payroll', path: '/admin/payroll' },
    { name: 'Users & Permissions', path: '/admin/users' }
]

interface HeaderProps {
    onMenuClick: () => void
}

function Header({ onMenuClick }: HeaderProps) {

    const { user, logout } = useAuth()
    const navigate = useNavigate()

    const [search, setSearch] = useState('')
    const [searchOpen, setSearchOpen] = useState(false)

    const [activeDropdown, setActiveDropdown] =
        useState<'notifications' | 'profile' | null>(null)

    // Real count will come from the backend.
    const {
        notifications,
        unreadCount: unreadCountQuery,
        markAsRead,
        markAllAsRead
    } = useNotifications(
        activeDropdown === 'notifications'
    )

    const unreadCount =
        unreadCountQuery.data?.unreadCount ?? null

    const notificationList =
        notifications.data ?? []

    const notificationBusy =
        markAsRead.isPending || markAllAsRead.isPending

    const filteredModules = modules.filter(module =>
        module.name.toLowerCase().includes(
            search.trim().toLowerCase()
        )
    )

    const openModule = (path: string) => {
        navigate(path)
        setSearch('')
        setSearchOpen(false)
        setActiveDropdown(null)
    }

    const toggleDropdown = (
        dropdown: 'notifications' | 'profile'
    ) => {
        setSearchOpen(false)

        setActiveDropdown(previous =>
            previous === dropdown ? null : dropdown
        )
    }

    return (

        <header className="sticky top-0 z-30 flex
                           min-h-[76px] items-center
                           justify-between gap-4
                           border-b border-white/10
                           bg-[#061522]/80 px-4 py-3
                           backdrop-blur-xl md:px-6">

            {/* Mobile Menu */}

            <button
                onClick={onMenuClick}
                aria-label="Open menu"
                className="text-slate-200 lg:hidden"
            >
                <Menu size={24} />
            </button>

            {/* College Name */}

            <div className="hidden xl:block">

                <h1 className="text-sm font-bold text-white">
                    Basaveshwar Engineering College
                </h1>

                <p className="mt-1 text-[11px] text-slate-400">
                    Smart College ERP Management System
                </p>

            </div>

            {/* Module Search */}

            <div className="relative min-w-0 max-w-md flex-1">

                <form
                    onSubmit={event => {
                        event.preventDefault()

                        if (search.trim() && filteredModules.length) {
                            openModule(filteredModules[0].path)
                        }
                    }}
                >

                    <div className="flex items-center gap-3
                                    rounded-lg border border-white/10
                                    bg-black/20 px-4 py-2.5">

                        <input
                            type="search"
                            aria-label="Search ERP modules"
                            placeholder="Search modules..."
                            value={search}
                            onFocus={() => {
                                setSearchOpen(true)
                                setActiveDropdown(null)
                            }}
                            onChange={event => {
                                setSearch(event.target.value)
                                setSearchOpen(true)
                            }}
                            onKeyDown={event => {
                                if (event.key === 'Escape') {
                                    setSearchOpen(false)
                                }
                            }}
                            className="w-full min-w-0
                                       bg-transparent text-sm
                                       text-white outline-none
                                       placeholder:text-slate-400"
                        />

                        <button
                            type="submit"
                            aria-label="Search"
                            className="cursor-pointer text-slate-300"
                        >
                            <Search size={20} />
                        </button>

                    </div>

                </form>

                {/* Search Results */}

                {searchOpen && (

                    <div className="absolute left-0 right-0
                                    top-full mt-2 max-h-80
                                    overflow-y-auto rounded-xl
                                    border border-slate-700
                                    bg-[#102330] p-2 shadow-2xl">

                        <div className="flex items-center
                                        justify-between px-3 py-2">

                            <p className="text-xs text-slate-400">
                                ERP Modules
                            </p>

                            <button
                                aria-label="Close search"
                                onClick={() => setSearchOpen(false)}
                            >
                                <X size={16} />
                            </button>

                        </div>

                        {filteredModules.length === 0 ? (

                            <p className="p-3 text-sm text-slate-400">
                                No matching modules.
                            </p>

                        ) : (

                            filteredModules.map(module => (

                                <button
                                    key={module.path}
                                    onClick={() => openModule(module.path)}
                                    className="block w-full rounded-lg
                                               px-3 py-2.5 text-left
                                               text-sm text-slate-200
                                               hover:bg-white/10
                                               cursor-pointer"
                                >
                                    {module.name}
                                </button>

                            ))

                        )}

                    </div>

                )}

            </div>

            {/* Header Actions */}

            <div className="flex shrink-0 items-center
                            gap-3 md:gap-5">

                {/* Notifications */}

                <div className="relative">

                    <button
                        onClick={() => toggleDropdown('notifications')}
                        aria-label="Notifications"
                        aria-expanded={activeDropdown === 'notifications'}
                        className="relative rounded-lg p-2
                                   text-slate-200 hover:bg-white/10
                                   cursor-pointer"
                    >

                        <Bell size={23} />

                        {unreadCount !== null && unreadCount > 0 && (

                            <span className="absolute -right-1 -top-1
                                             flex min-h-5 min-w-5
                                             items-center justify-center
                                             rounded-full bg-red-500
                                             px-1 text-[10px]
                                             font-bold text-white">

                                {unreadCount > 99 ? '99+' : unreadCount}

                            </span>

                        )}

                    </button>



                    {/* Notification Dropdown */}

                    {activeDropdown === 'notifications' && (

                        <div className="absolute right-0 top-full mt-4
                    w-[min(320px,calc(100vw-32px))]
                    sm:w-96 rounded-xl border
                    border-slate-700 bg-[#102330]
                    shadow-2xl">

                            {/* Header */}

                            <div className="flex items-center
                        justify-between gap-2
                        border-b border-slate-700 p-4">

                                <div>
                                    <h3 className="font-bold text-white">
                                        Notifications
                                    </h3>

                                    <p className="mt-1 text-xs text-slate-400">
                                        {unreadCount === null
                                            ? 'Unread count unavailable'
                                            : `${unreadCount} unread notifications`}
                                    </p>
                                </div>

                                <div className="flex items-center gap-3">

                                    <button
                                        disabled={
                                            notificationBusy ||
                                            !unreadCount
                                        }
                                        onClick={() => markAllAsRead.mutate()}
                                        className="text-xs text-blue-400
                               hover:text-blue-300
                               disabled:opacity-40
                               cursor-pointer"
                                    >
                                        Mark all as read
                                    </button>

                                    <button
                                        aria-label="Close notifications"
                                        onClick={() => setActiveDropdown(null)}
                                    >
                                        <X size={18} />
                                    </button>

                                </div>
                            </div>

                            {/* Notification List */}

                            <div className="max-h-[420px] overflow-y-auto">

                                {notifications.isPending ? (

                                    <p className="p-8 text-center
                              text-sm text-slate-400">
                                        Loading notifications...
                                    </p>

                                ) : notifications.isError ? (

                                    <div className="p-8 text-center">

                                        <p className="text-sm text-red-400">
                                            Unable to load notifications.
                                        </p>

                                        <button
                                            onClick={() => notifications.refetch()}
                                            className="mt-3 text-sm text-blue-400"
                                        >
                                            Try again
                                        </button>

                                    </div>

                                ) : notificationList.length === 0 ? (

                                    <div className="flex flex-col items-center
                                gap-3 p-8 text-center">

                                        <Bell
                                            size={36}
                                            className="text-slate-500"
                                        />

                                        <p className="text-sm text-slate-300">
                                            No notifications yet
                                        </p>

                                        <p className="text-xs text-slate-500">
                                            New updates will appear here.
                                        </p>

                                    </div>

                                ) : (

                                    notificationList.map(notification => (

                                        <button
                                            key={notification.id}
                                            disabled={notificationBusy}
                                            onClick={() => {

                                                if (!notification.read) {
                                                    markAsRead.mutate(
                                                        notification.id
                                                    )
                                                }

                                            }}
                                            className={`flex w-full items-start
                                    gap-3 border-b
                                    border-slate-700/50 p-4
                                    text-left transition-colors
                                    hover:bg-white/10
                                    ${notification.read
                                                ? ''
                                                : 'bg-blue-500/5'
                                            }`}
                                        >

                                            <div className="flex h-10 w-10
                                        shrink-0 items-center
                                        justify-center rounded-lg
                                        bg-blue-500/15
                                        text-blue-400">

                                                <Bell size={19} />

                                            </div>

                                            <div className="min-w-0 flex-1">

                                                <p className="text-sm font-semibold
                                          text-white">
                                                    {notification.title}
                                                </p>

                                                <p className="mt-1 break-words
                                          text-xs leading-relaxed
                                          text-slate-300">
                                                    {notification.message}
                                                </p>

                                                <p className="mt-2 text-[10px]
                                          text-slate-500">

                                                    {notification.type}

                                                    {' · '}

                                                    {new Date(
                                                        notification.createdAt + '+05:30'
                                                    ).toLocaleString('en-IN', {
                                                        timeZone: 'Asia/Kolkata',
                                                        dateStyle: 'medium',
                                                        timeStyle: 'short'
                                                    })}

                                                </p>

                                            </div>

                                            {!notification.read && (

                                                <span className="mt-2 h-2 w-2
                                             shrink-0 rounded-full
                                             bg-blue-400" />

                                            )}

                                        </button>

                                    ))

                                )}

                            </div>

                            {/* Mutation Error */}

                            {(markAsRead.isError || markAllAsRead.isError) && (

                                <p className="p-3 text-center
                          text-xs text-red-400">
                                    Unable to update notifications.
                                    Please try again.
                                </p>

                            )}

                            {/* Footer */}

                            <div className="border-t border-slate-700
                        p-3 text-center">

                                <p className="text-[11px] text-slate-500">
                                    Showing up to 20 recent notifications
                                </p>

                            </div>

                        </div>

                    )}
                </div>
                {/* Calendar */}

                <Link
                    to="/admin/events"
                    title="College Events"
                    aria-label="College events calendar"
                    onClick={() => {
                        setActiveDropdown(null)
                        setSearchOpen(false)
                    }}
                    className="hidden rounded-lg p-2
                               text-slate-200
                               hover:bg-white/10 sm:block"
                >
                    <CalendarDays size={23} />
                </Link>

                {/* Administrator Profile */}

                <div className="relative">

                    <button
                        onClick={() => toggleDropdown('profile')}
                        aria-label="Administrator profile"
                        aria-expanded={activeDropdown === 'profile'}
                        className="flex items-center gap-3
                                   cursor-pointer"
                    >

                        <div className="relative flex h-11 w-11
                                        items-center justify-center
                                        rounded-full
                                        border border-blue-400/30
                                        bg-blue-500/20 text-blue-300">

                            <ShieldCheck size={24} />

                            <span className="absolute bottom-0 right-0
                                             h-3 w-3 rounded-full
                                             border-2 border-slate-900
                                             bg-green-400" />

                        </div>

                        <div className="hidden text-left md:block">

                            <p className="text-sm font-semibold
                                          text-white">
                                Admin
                            </p>

                            <p className="text-[11px] text-slate-400">
                                Administrator
                            </p>

                        </div>

                        <ChevronDown
                            size={16}
                            className="hidden text-slate-400 md:block"
                        />

                    </button>

                    {/* Profile Dropdown */}

                    {activeDropdown === 'profile' && (

                        <div className="absolute right-0 top-full
                                        mt-4 w-64 rounded-xl
                                        border border-slate-700
                                        bg-[#102330] p-4 shadow-2xl">

                            <p className="font-semibold text-white">
                                Administrator
                            </p>

                            <p className="mt-1 break-all
                                          text-xs text-slate-400">
                                {user?.email}
                            </p>

                            <p className="mt-2 text-xs text-green-400">
                                Active session
                            </p>

                            <div className="my-4 border-t
                                            border-slate-700" />

                            <button
                                onClick={logout}
                                className="flex w-full items-center
                                           gap-3 rounded-lg p-3
                                           text-sm text-red-400
                                           hover:bg-red-500/10
                                           cursor-pointer"
                            >

                                <LogOut size={18} />

                                Logout

                            </button>

                        </div>

                    )}

                </div>

            </div>

        </header>

    )
}

export default Header
