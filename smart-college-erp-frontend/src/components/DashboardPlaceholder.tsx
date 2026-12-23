import { LogOut, ShieldCheck } from 'lucide-react'
import { useAuth } from '../hooks/useAuth'
import { useNavigate } from 'react-router-dom'

interface DashboardPlaceholderProps {
    title: string
}

function DashboardPlaceholder({
                                  title
                              }: DashboardPlaceholderProps) {

    const { user, logout } = useAuth()
    const navigate = useNavigate()

    const handleLogout = () => {
        logout()
        navigate('/login', { replace: true })
    }

    return (
        <main className="min-h-screen bg-slate-950
                         flex items-center justify-center p-6">

            <section className="w-full max-w-lg
                                rounded-2xl border
                                border-slate-700
                                bg-slate-900 p-10
                                text-center text-white">

                <ShieldCheck
                    size={56}
                    className="mx-auto mb-5 text-green-400"
                />

                <h1 className="text-3xl font-bold">
                    {title}
                </h1>

                <p className="mt-3 text-green-400">
                    Authentication successful
                </p>

                <div className="mt-6 space-y-3
                                rounded-xl bg-slate-800
                                p-5 text-left">

                    <p>
                        Email: {user?.email}
                    </p>

                    <p>
                        Role: {user?.role}
                    </p>

                    <p>
                        Session: Active
                    </p>

                </div>

                <button
                    onClick={handleLogout}
                    className="mt-6 flex w-full
                               items-center justify-center
                               gap-2 rounded-xl bg-red-600
                               py-3 font-semibold text-white
                               hover:bg-red-700 cursor-pointer"
                >
                    <LogOut size={18} />
                    Logout
                </button>

            </section>

        </main>
    )
}

export default DashboardPlaceholder