import {
    Link
} from 'react-router'

function NotFoundPage() {
    return (
        <div className="not-found-page">

      <span>
        404
      </span>

            <h1>
                Sayfa bulunamadı.
            </h1>

            <p>
                Aradığın sayfa mevcut değil.
            </p>

            <Link
                className="primary-button link-button"
                to="/app"
            >
                Ana sayfaya dön
            </Link>

        </div>
    )
}

export default NotFoundPage