function Panel({
                   title,
                   description,
                   actions,
                   children,
                   className = ''
               }) {
    return (
        <section
            className={`panel ${className}`}
        >

            {
                (title || actions) && (
                    <div className="panel-header">

                        <div>

                            {title && (
                                <h2>
                                    {title}
                                </h2>
                            )}

                            {description && (
                                <p>
                                    {description}
                                </p>
                            )}

                        </div>

                        {actions && (
                            <div className="panel-actions">
                                {actions}
                            </div>
                        )}

                    </div>
                )
            }

            <div className="panel-body">
                {children}
            </div>

        </section>
    )
}

export default Panel