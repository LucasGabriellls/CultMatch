import './LoadingState.css'

function LoadingState({ children, className = '' }) {
  return (
    <p
      className={`async-loading ${className}`.trim()}
      aria-live="polite"
      role="status"
    >
      <span className="async-loading__spinner" aria-hidden="true" />
      {children}
    </p>
  )
}

export default LoadingState
