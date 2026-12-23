
import {
    LayoutDashboard,
    GraduationCap,
    Users,
    Contact,
    BookOpen,
    ClipboardCheck,
    FileText,
    Wallet,
    CalendarDays,
    Calendar,
    Banknote,
    ShieldCheck,
    LogOut,
    X,
    ChevronRight
} from 'lucide-react'

import { NavLink } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import logo from '../assets/college-logo.png'
import { useDashboard } from '../hooks/useDashboard'

const menuItems = [

    {
        name: 'Dashboard',
        icon: LayoutDashboard,
        path: 'dashboard'
    },
    {
        name: 'Academics',
        icon: BookOpen,
        path: 'academics'
    },
    {
        name: 'Students',
        icon: GraduationCap,
        path: 'students'
    },
    {
        name: 'Faculty',
        icon: Users,
        path: 'faculty'
    },
    {
        name: 'Employees',
        icon: Contact,
        path: 'employees'
    },
    {
        name: 'Examinations',
        icon: FileText,
        path: 'examinations'
    },
    {
        name: 'Attendance',
        icon: ClipboardCheck,
        path: 'attendance'
    },
    {
        name: 'Fees Management',
        icon: Wallet,
        path: 'fees'
    },
    {
        name: 'Timetable',
        icon: CalendarDays,
        path: 'timetable'
    },
    {
        name: 'Events',
        icon: Calendar,
        path: 'events'
    },
    {
        name: 'Payroll',
        icon: Banknote,
        path: 'payroll'
    },
    {
        name: 'Users & Permissions',
        icon: ShieldCheck,
        path: 'users'
    }

]

interface SidebarProps {
    isOpen: boolean
    onClose: () => void
}

function Sidebar({
                     isOpen,
                     onClose
                 }: SidebarProps) {

    const { logout } = useAuth()
    const { data, isPending, isError } = useDashboard()

    return (

        <>

            {/* Mobile Overlay */}

            {isOpen && (

                <div
                    className="fixed inset-0 z-40
                               bg-black/60 lg:hidden"
                    onClick={onClose}
                />

            )}

            <aside
                className={`fixed left-0 top-0 z-50
                            flex h-dvh w-60 flex-col
                            border-r border-white/10
                            bg-[#061522]
                            text-white transition-transform
                            duration-300 lg:translate-x-0
                            ${isOpen
                    ? 'translate-x-0'
                    : '-translate-x-full'
                }`}
            >

                {/* College Branding */}

                <div className="flex min-h-[76px]
                                items-center gap-3
                                border-b border-white/10
                                px-4 py-3">

                    <img
                        src={logo}
                        alt="College Logo"
                        className="h-11 w-11 rounded-lg
                                   bg-white object-contain p-1"
                    />

                    <div className="min-w-0 flex-1">

                        <p className="text-base font-bold
                                      text-white">

                            BEC ERP System

                        </p>

                        <p className="mt-1 text-[11px]
                                      text-slate-400">

                            Manage. Automate. Excel.

                        </p>

                    </div>

                    <button
                        onClick={onClose}
                        aria-label="Close menu"
                        className="lg:hidden"
                    >

                        <X size={20} />

                    </button>

                </div>

                {/* Navigation */}

                <nav className="min-h-0 flex-1
                                overflow-y-auto px-3 py-4">

                    <p className="mb-3 px-3 text-[10px]
                                  font-semibold tracking-widest
                                  text-slate-500">

                        MAIN MENU

                    </p>

                    <div className="space-y-1">

                        {menuItems.map((item) => (

                            <NavLink
                                key={item.path}
                                to={`/admin/${item.path}`}
                                onClick={onClose}
                                className={({ isActive }) =>
                                    `group flex items-center
                                     gap-3 rounded-lg
                                     border px-3 py-2.5
                                     text-[13px] font-medium
                                     transition-all
                                     ${isActive
                                        ? 'border-indigo-400/20 bg-gradient-to-r from-indigo-700/80 to-blue-600/50 text-white'
                                        : 'border-transparent text-slate-300 hover:bg-white/5 hover:text-white'
                                    }`
                                }
                            >

                                <item.icon
                                    size={18}
                                    className="shrink-0"
                                />

                                <span className="flex-1">

                                    {item.name}

                                </span>

                                {item.path !== 'dashboard' && (

                                    <ChevronRight
                                        size={13}
                                        className="text-slate-500"
                                    />

                                )}

                            </NavLink>

                        ))}

                    </div>

                </nav>

                {/* Academic Year */}

                <div className="px-3 pb-3">

                    <div className="rounded-xl
                                    border border-white/10
                                    bg-white/[0.03] p-3">

                        <p className="text-xs text-slate-400">

                            Academic Year

                        </p>

                        <div className="mt-2 flex
                                        items-center gap-2">

                            <CalendarDays
                                size={16}
                                className="text-blue-300"
                            />

                            <p className="text-sm
              font-medium
              text-slate-200">

                                {data?.academicYear
                                    ?? (isPending
                                        ? 'Loading...'
                                        : isError
                                            ? 'Unavailable'
                                            : 'No active year')}

                            </p>

                        </div>

                    </div>

                </div>

                {/* Logout */}

                <div className="border-t
                                border-white/10 p-3">

                    <button
                        onClick={logout}
                        className="flex w-full items-center
                                   gap-3 rounded-lg
                                   px-3 py-3 text-sm
                                   font-medium text-red-400
                                   transition-colors
                                   hover:bg-red-500/10
                                   cursor-pointer"
                    >

                        <LogOut size={18} />

                        Logout

                    </button>

                </div>

            </aside>

        </>

    )
}

export default Sidebar
