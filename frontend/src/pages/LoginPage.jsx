import {
    useState
} from 'react'

import {
    Link,
    Navigate,
    useLocation,
    useNavigate
} from 'react-router'

import {
    useAuth
} from '../context/AuthContext'

function LoginPage() {
    const {
        login,
        isAuthenticated
    } = useAuth()

    const navigate =
        useNavigate()

    const location =
        useLocation()

    const [email, setEmail] =
        useState('')

    const [password, setPassword] =
        useState('')

    const [error, setError] =
        useState('')

    const [loading, setLoading] =
        useState(false)

    if (isAuthenticated) {
        return (
            <Navigate
                to="/app"
                replace
            />
        )
    }

    async function handleSubmit(event) {
        event.preventDefault()

        setError('')
        setLoading(true)

        try {
            await login(
                email,
                password
            )

            navigate('/app', {
                replace: true
            })

        } catch (err) {
            setError(
                err.message ||
                'Giriş yapılamadı.'
            )

        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="auth-page">

            <div className="auth-brand-panel">

                <div className="brand-badge">
                    EKİPAKIŞ
                </div>

                <div className="auth-brand-content">

                    <h1>
                        Ekibin işi
                        <br />
                        akışında kalsın.
                    </h1>

                    <p>
                        Görevleri yönet,
                        günlük ilerlemeyi takip et,
                        engelleri gör ve ekibinle
                        aynı noktada kal.
                    </p>

                    <div className="brand-features">

                        <div>
                            <span>01</span>
                            <p>Görev yönetimi</p>
                        </div>

                        <div>
                            <span>02</span>
                            <p>Günlük durum takibi</p>
                        </div>

                        <div>
                            <span>03</span>
                            <p>Ekip dashboard'u</p>
                        </div>

                    </div>

                </div>

            </div>

            <div className="auth-form-panel">

                <form
                    className="auth-card"
                    onSubmit={handleSubmit}
                >

                    <div className="auth-header">

            <span className="eyebrow">
              TEKRAR HOŞ GELDİN
            </span>

                        <h2>
                            Hesabına giriş yap
                        </h2>

                        <p>
                            Ekip çalışmalarına
                            kaldığın yerden devam et.
                        </p>

                    </div>

                    {
                        location.state?.registered &&
                        (
                            <div className="success-message">
                                Kayıt başarılı.
                                Şimdi giriş yapabilirsin.
                            </div>
                        )
                    }

                    {
                        error &&
                        (
                            <div className="error-message">
                                {error}
                            </div>
                        )
                    }

                    <div className="form-group">

                        <label htmlFor="email">
                            E-posta
                        </label>

                        <input
                            id="email"
                            type="email"
                            placeholder="ornek@mail.com"
                            value={email}
                            onChange={
                                event =>
                                    setEmail(
                                        event.target.value
                                    )
                            }
                            required
                        />

                    </div>

                    <div className="form-group">

                        <div className="label-row">

                            <label htmlFor="password">
                                Şifre
                            </label>

                        </div>

                        <input
                            id="password"
                            type="password"
                            placeholder="••••••••"
                            value={password}
                            onChange={
                                event =>
                                    setPassword(
                                        event.target.value
                                    )
                            }
                            required
                        />

                    </div>

                    <button
                        className="primary-button"
                        type="submit"
                        disabled={loading}
                    >

                        {
                            loading
                                ? 'Giriş yapılıyor...'
                                : 'Giriş Yap'
                        }

                    </button>

                    <p className="auth-footer-text">

                        Henüz hesabın yok mu?

                        {' '}

                        <Link to="/register">
                            Hesap oluştur
                        </Link>

                    </p>

                </form>

            </div>

        </div>
    )
}

export default LoginPage