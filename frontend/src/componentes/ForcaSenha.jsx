const ROTULOS = { FRACA: 'Fraca', MEDIA: 'Média', FORTE: 'Forte' };

export default function ForcaSenha({ avaliacao }) {
  if (!avaliacao) return null;
  const nivel = avaliacao.forca.toLowerCase();
  return (
    <div className={`forca forca-${nivel}`}>
      <div className="forca-barra"><span /><span /><span /></div>
      <strong>Senha {ROTULOS[avaliacao.forca].toLowerCase()}</strong>
      {avaliacao.forca !== 'FORTE' && avaliacao.sugestoes.length > 0 && (
        <ul>{avaliacao.sugestoes.map((s) => <li key={s}>{s}</li>)}</ul>
      )}
    </div>
  );
}
