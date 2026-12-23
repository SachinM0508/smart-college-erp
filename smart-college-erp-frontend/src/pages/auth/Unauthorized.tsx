import { ShieldAlert, ArrowLeft } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../hooks/useAuth'
import { roleRoutes } from '../../utils/roleRoutes'

function Unauthorized() {

    const navigate = useNavigate()
    const { user } = useAuth()

    const goBack = () => {
        navigate(
            user ? roleRoutes[user.role] : '/login',
            { replace: true }
        )
    }

    return (
        <main className="min-h-screen bg-slate-950
                         flex items-center justify-center
                         p-6 text-white">

            <div className="text-center">

                <ShieldAlert
                    size={80}
                    className="mx-auto mb-6 text-red-500"
                />

                <h1 className="text-7xl font-bold">
                    403
                </h1>

                <h2 className="mt-4 text-3xl font-bold">
                    Access Denied
                </h2>

                <p className="mt-3 text-slate-400">
                    You do not have permission to access
                    this page.
                </p>

                <button
                    onClick={goBack}
                    className="mx-auto mt-8 flex
                               items-center gap-2
                               rounded-xl bg-blue-600
                               px-6 py-3 text-white
                               hover:bg-blue-700 cursor-pointer"
                >
                    <ArrowLeft size={18} />
                    Return to Dashboard
                </button>

            </div>

        </main>
    )
}

export default Unauthorized