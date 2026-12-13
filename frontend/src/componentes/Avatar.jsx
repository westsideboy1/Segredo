const CORES = ['#3b82f6', '#06b6d4', '#6366f1', '#0ea5e9', '#14b8a6', '#8b5cf6'];

export default function Avatar({ nome, tamanho = 36 }) {
  const partes = nome.trim().split(/\s+/);
  const iniciais = (partes[0][0] + (partes.length > 1 ? partes[partes.length - 1][0] : '')).toUpperCase();
  const cor = CORES[[...nome].reduce((soma, letra) => soma + letra.charCodeAt(0), 0) % CORES.length];
  return (
    <span className="avatar" style={{ width: tamanho, height: tamanho, background: cor, fontSize: tamanho * 0.4 }}>
      {iniciais}
    </span>
  );
}
