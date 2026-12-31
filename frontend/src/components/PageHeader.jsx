function PageHeader({
                        kicker,
                        title,
                        description,
                        actions
                    }) {
    return (
        <div className="page-header">

            <div className="page-header-copy">

                {kicker && (
                    <span className="page-kicker">
            {kicker}
          </span>
                )}

                <h1>
                    {title}
                </h1>

                {description && (
                    <p>
                        {description}
                    </p>
                )}

            </div>

            {actions && (
                <div className="page-header-actions">
                    {actions}
                </div>
            )}

        </div>
    )
}

export default PageHeader
