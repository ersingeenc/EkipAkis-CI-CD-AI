import {
    useState
} from 'react'

import {
    Link,
    Navigate,
    useNavigate
} from 'react-router'

import {
    useAuth
} from '../context/AuthContext'

function RegisterPage() {
    const {
        register,
        isAuthenticated
    } = useAuth()

    const navigate =
        useNavigate()

    const [name, setName] =
        useState('')

    const [email, setEmail] =
        useState('')

    const [password, setPassword] =
        useState('')

    const [
        confirmPassword,
        setConfirmPassword
    ] = useState('')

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

        if (
            password !==
            confirmPassword
        ) {
            setError(
                'Şifreler birbiriyle eşleşmiyor.'
            )

            return
        }

        setLoading(true)

        try {
            await register(
                name,
                email,
                password
            )

            navigate(
                '/login',
                {
                    replace: true,
                    state: {
                        registered: true
                    }
                }
            )

        } catch (err) {
            if (
                err.data?.validationErrors
            ) {
                const firstError =
                    Object.values(
                        err.data.validationErrors
                    )[0]

                setError(firstError)

            } else {
                setError(
                    err.message ||
                    'Kayıt işlemi başarısız.'
                )
            }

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
                        Ekibine
                        <br />
                        katıl.
                    </h1>

                    <p>
                        Workspace'lerini oluştur,
                        görevleri planla ve
                        günlük ekip akışını
                        tek yerden yönet.
                    </p>

                    <div className="auth-quote">

            <span>
              “
            </span>

                        <p>
                            İyi ekipler daha çok
                            toplantı yapan değil,
                            ne yaptığını bilen
                            ekiplerdir.
                        </p>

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
              EKİPAKIŞ'A KATIL
            </span>

                        <h2>
                            Hesabını oluştur
                        </h2>

                        <p>
                            Birkaç saniye içinde
                            başlamaya hazırsın.
                        </p>

                    </div>

                    {
                        error &&
                        (
                            <div className="error-message">
                                {error}
                            </div>
                        )
                    }

                    <div className="form-group">

                        <label htmlFor="name">
                            Ad Soyad
                        </label>

                        <input
                            id="name"
                            type="text"
                            placeholder="Ersin Genç"
                            value={name}
                            onChange={
                                event =>
                                    setName(
                                        event.target.value
                                    )
                            }
                            required
                        />

                    </div>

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

                    <div className="form-row">

                        <div className="form-group">

                            <label htmlFor="password">
                                Şifre
                            </label>

                            <input
                                id="password"
                                type="password"
                                placeholder="En az 6 karakter"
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

                        <div className="form-group">

                            <label htmlFor="confirmPassword">
                                Şifre Tekrar
                            </label>

                            <input
                                id="confirmPassword"
                                type="password"
                                placeholder="Şifreni tekrar gir"
                                value={confirmPassword}
                                onChange={
                                    event =>
                                        setConfirmPassword(
                                            event.target.value
                                        )
                                }
                                required
                            />

                        </div>

                    </div>

                    <button
                        className="primary-button"
                        type="submit"
                        disabled={loading}
                    >

                        {
                            loading
                                ? 'Hesap oluşturuluyor...'
                                : 'Hesap Oluştur'
                        }

                    </button>

                    <p className="auth-footer-text">

                        Zaten hesabın var mı?

                        {' '}

                        <Link to="/login">
                            Giriş yap
                        </Link>

                    </p>

                </form>

            </div>

        </div>
    )
}

export default RegisterPage