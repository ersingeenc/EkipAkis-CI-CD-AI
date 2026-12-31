import {
    useAuth
} from '../context/AuthContext'

function HomePage() {
    const { user } =
        useAuth()

    return (
        <div className="home-page">

            <section className="welcome-section">

                <div>

          <span className="eyebrow">
            GENEL BAKIŞ
          </span>

                    <h1>
                        Hoş geldin,
                        {' '}
                        {user?.name}.
                    </h1>

                    <p>
                        EkipAkış çalışma alanın hazır.
                        Bir sonraki adımda workspace
                        ve dashboard verilerini
                        buraya bağlayacağız.
                    </p>

                </div>

            </section>

            <section className="setup-grid">

                <article className="setup-card">

          <span className="setup-number">
            01
          </span>

                    <h3>
                        Workspace
                    </h3>

                    <p>
                        Üyesi olduğun ekip çalışma
                        alanları burada listelenecek.
                    </p>

                    <span className="coming-soon">
            Sonraki adım
          </span>

                </article>

                <article className="setup-card">

          <span className="setup-number">
            02
          </span>

                    <h3>
                        Dashboard
                    </h3>

                    <p>
                        Görev, blocker ve ekip
                        durum özetleri gösterilecek.
                    </p>

                    <span className="coming-soon">
            Sonraki adım
          </span>

                </article>

                <article className="setup-card">

          <span className="setup-number">
            03
          </span>

                    <h3>
                        Görevler
                    </h3>

                    <p>
                        TODO, devam eden ve
                        tamamlanan görevler
                        yönetilecek.
                    </p>

                    <span className="coming-soon">
            Hazırlanıyor
          </span>

                </article>

            </section>

        </div>
    )
}

export default HomePage