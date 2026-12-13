export default function Modal({ titulo, aoFechar, children }) {
  return (
    <div className="fundo-modal" onMouseDown={(e) => e.target === e.currentTarget && aoFechar()}>
      <div className="modal">
        <header className="modal-topo">
          <h2>{titulo}</h2>
          <button className="botao-icone" onClick={aoFechar} aria-label="Fechar">✕</button>
        </header>
        {children}
      </div>
    </div>
  );
}
