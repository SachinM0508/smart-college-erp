
import { useState } from 'react'
import { Outlet, useLocation } from 'react-router-dom'

import Sidebar from '../components/Sidebar'
import Header from '../components/Header'
import campus from '../assets/college-campus.jpg'

function DashboardLayout() {

    const [sidebarOpen, setSidebarOpen] = useState(false)

    const location = useLocation()

    const isDashboard =
        location.pathname === '/admin/dashboard'

    return (

        <div
            className="relative min-h-screen
                       bg-[#06121e] text-white"
        >

            {/* Full Dashboard Background */}

            {isDashboard && (

                <div
                    aria-hidden="true"
                    className="pointer-events-none fixed
                               inset-0 lg:left-60"
                    style={{
                        backgroundImage: `
                            linear-gradient(
                                180deg,
                                rgba(3, 12, 22, 0.30) 0%,
                                rgba(3, 12, 22, 0.12) 30%,
                                rgba(3, 12, 22, 0.65) 65%,
                                #06121e 100%
                            ),
                            url(${campus})
                        `,
                        backgroundSize: 'cover',
                        backgroundPosition: 'center top',
                        backgroundRepeat: 'no-repeat'
                    }}
                />

            )}

            {/* Sidebar */}

            <Sidebar
                isOpen={sidebarOpen}
                onClose={() => setSidebarOpen(false)}
            />

            {/* Main Application */}

            <div className="relative min-w-0 lg:ml-60">

                <Header
                    onMenuClick={() => setSidebarOpen(true)}
                />

                <main className="p-4 md:p-5 xl:p-6">

                    <Outlet />

                </main>

            </div>

        </div>

    )
}

export default DashboardLayout
