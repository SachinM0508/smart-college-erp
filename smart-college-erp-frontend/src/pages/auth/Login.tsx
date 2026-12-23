
import { useState } from 'react'
import type { FormEvent } from 'react'
import { Eye, EyeOff, ArrowRight, LoaderCircle } from 'lucide-react'
import axios from 'axios'

import { login } from '../../api/authService'
import campus from '../../assets/college-campus.jpg'
import logo from '../../assets/college-logo.png'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../hooks/useAuth'
import { roleRoutes } from '../../utils/roleRoutes'


function Login() {
    const navigate = useNavigate()
    const { login: authenticate } = useAuth()
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [showPassword, setShowPassword] = useState(false)
    const [loading, setLoading] = useState(false)
    const [error, setError] = useState('')

    const handleLogin = async (
        e: FormEvent<HTMLFormElement>
    ) => {

        e.preventDefault()

        setError('')
        setLoading(true)

        try {

            const response = await login({
                email: email.trim(),
                password
            })

            const dashboardPath = roleRoutes[response.role]

            if (!dashboardPath || !response.token || !response.email) {
                setError('Invalid authentication response.')
                return
            }

            authenticate({
                token: response.token,
                email: response.email,
                role: response.role
            })

            navigate(dashboardPath, { replace: true })

        } catch (err) {

            if (axios.isAxiosError(err)) {

                if (
                    err.response?.status === 401 ||
                    err.response?.status === 403
                ) {
                    setError('Invalid email or password.')
                } else if (!err.response) {
                    setError('Unable to connect to the server.')
                } else {
                    setError('Login failed. Please try again.')
                }

            } else {
                setError('An unexpected error occurred.')
            }

        } finally {
            setLoading(false)
        }
    }

    return (

        <main
            className="flex items-center justify-center p-5"
            style={{
                width: '100%',
                minHeight: '100vh',
                backgroundImage: `
                    linear-gradient(
                        rgba(3, 15, 30, 0.58),
                        rgba(3, 15, 30, 0.65)
                    ),
                    url(${campus})
                `,
                backgroundSize: 'cover',
                backgroundPosition: 'center',
                backgroundRepeat: 'no-repeat'
            }}
        >

            {/* Login Card */}

            <section
                className="w-full rounded-3xl shadow-2xl"
                style={{
                    maxWidth: '580px',
                    padding: 'clamp(24px, 4vw, 40px)',
                    backgroundColor: 'rgba(255,255,255,0.97)',
                    color: '#0f172a'
                }}
            >

                {/* College Logo and Name */}

                <div className="text-center">

                    <img
                        src={logo}
                        alt="Basaveshwar Engineering College Logo"
                        style={{
                            display: 'block',
                            width: '100px',
                            height: '110px',
                            objectFit: 'contain',
                            margin: '0 auto 16px',
                            mixBlendMode: 'multiply'
                        }}
                    />

                    <h1
                        style={{
                            display: 'block',
                            color: '#0f172a',
                            fontSize: 'clamp(20px, 3vw, 25px)',
                            fontWeight: 800,
                            lineHeight: 1.3,
                            textAlign: 'center',
                            margin: 0
                        }}
                    >
                        BASAVESHWAR ENGINEERING COLLEGE
                    </h1>

                    <p
                        className="mt-2 text-sm font-bold
                                   tracking-widest text-blue-700"
                    >
                        VIDYAGIRI, BAGALKOT
                    </p>

                    <div
                        className="mx-auto my-5 h-1 w-16
                                   rounded-full bg-cyan-500"
                    />

                    <h2
                        style={{
                            display: 'block',
                            color: '#0f172a',
                            fontSize: '30px',
                            fontWeight: 800,
                            lineHeight: 1.3,
                            margin: 0,
                            textAlign: 'center'
                        }}
                    >
                        ERP LOGIN
                    </h2>

                    <p
                        className="mt-2 text-sm
                                   leading-relaxed text-slate-600"
                    >
                        Sign in to access the College ERP
                        Management System
                    </p>

                </div>

                {/* Login Form */}

                <form
                    onSubmit={handleLogin}
                    className="mt-6 space-y-5 text-left"
                >

                    {/* Email Address */}

                    <div>

                        <label
                            htmlFor="email"
                            className="mb-2 block text-sm
                                       font-bold tracking-wide
                                       text-slate-700"
                        >
                            EMAIL ADDRESS
                        </label>

                        <input
                            id="email"
                            type="email"
                            autoComplete="username"
                            placeholder="Enter your email address"
                            value={email}
                            onChange={(e) =>
                                setEmail(e.target.value)
                            }
                            required
                            className="w-full rounded-xl border
                                       border-slate-200 bg-white
                                       px-4 py-3.5 text-base
                                       text-slate-900 outline-none
                                       transition
                                       focus:border-blue-500
                                       focus:ring-2 focus:ring-blue-100"
                        />

                    </div>

                    {/* Password */}

                    <div>

                        <label
                            htmlFor="password"
                            className="mb-2 block text-sm
                                       font-bold tracking-wide
                                       text-slate-700"
                        >
                            PASSWORD
                        </label>

                        <div className="relative">

                            <input
                                id="password"
                                type={
                                    showPassword
                                        ? 'text'
                                        : 'password'
                                }
                                autoComplete="current-password"
                                placeholder="Enter your password"
                                value={password}
                                onChange={(e) =>
                                    setPassword(e.target.value)
                                }
                                required
                                className="w-full rounded-xl border
                                           border-slate-200 bg-white
                                           px-4 py-3.5 pr-14
                                           text-base text-slate-900
                                           outline-none transition
                                           focus:border-blue-500
                                           focus:ring-2
                                           focus:ring-blue-100"
                            />

                            <button
                                type="button"
                                aria-label={
                                    showPassword
                                        ? 'Hide password'
                                        : 'Show password'
                                }
                                onClick={() =>
                                    setShowPassword(!showPassword)
                                }
                                className="absolute right-4 top-1/2
                                           -translate-y-1/2
                                           cursor-pointer
                                           text-blue-600"
                            >
                                {showPassword
                                    ? <EyeOff size={20} />
                                    : <Eye size={20} />
                                }
                            </button>

                        </div>

                    </div>

                    {/* Error Message */}

                    {error && (
                        <div
                            role="alert"
                            className="rounded-lg border
                                       border-red-200 bg-red-50
                                       p-3 text-sm text-red-700"
                        >
                            {error}
                        </div>
                    )}



                    {/* Login Button */}

                    <button
                        type="submit"
                        disabled={loading}
                        className="flex w-full items-center
                                   justify-center gap-2
                                   rounded-xl py-4
                                   text-base font-bold text-white
                                   shadow-lg transition
                                   hover:brightness-110
                                   disabled:opacity-60
                                   cursor-pointer"
                        style={{
                            background:
                                'linear-gradient(100deg, #06a6d9, #2563eb)'
                        }}
                    >

                        {loading ? (
                            <>
                                <LoaderCircle
                                    size={20}
                                    className="animate-spin"
                                />
                                Signing in...
                            </>
                        ) : (
                            <>
                                LOGIN
                                <ArrowRight size={20} />
                            </>
                        )}

                    </button>

                </form>

                {/* Footer */}

                <footer
                    className="mt-6 border-t border-slate-200
                               pt-4 text-center"
                >

                    <p className="text-xs text-slate-500">
                        Smart College ERP Management System
                    </p>

                    <p className="mt-1 text-xs text-slate-400">
                        © {new Date().getFullYear()}
                        {' '}Basaveshwar Engineering College
                    </p>

                </footer>

            </section>

        </main>

    )
}

export default Login
