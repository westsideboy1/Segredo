import { useCallback, useEffect, useState } from 'react';
import { api } from './api.js';
import TelaAcesso from './componentes/TelaAcesso.jsx';
import TelaBloqueio from './componentes/TelaBloqueio.jsx';
import Cofre from './componentes/Cofre.jsx';

export default function App() {
  const [usuario, setUsuario] = useState(undefined);
  const [bloqueado, setBloqueado] = useState(false);
  const [aviso, setAviso] = useState(null);

  useEffect(() => {
    api('/auth/eu')
      .then(async (dados) => {
        const estado = await api('/cofre/estado');
        setBloqueado(estado.bloqueado);
        setUsuario(dados);
      })
      .catch(() => setUsuario(null));
  }, []);

  const avisar = useCallback((texto, tipo = 'ok') => {
    setAviso({ texto, tipo, id: Date.now() });
  }, []);

  useEffect(() => {
    if (!aviso) return;
    const temporizador = setTimeout(() => setAviso(null), 3000);
    return () => clearTimeout(temporizador);
  }, [aviso]);

  const tratarErro = useCallback((erro) => {
    if (erro.status === 401) setUsuario(null);
    else if (erro.status === 423) setBloqueado(true);
    else avisar(erro.message, 'erro');
  }, [avisar]);

  async function sair() {
    await api('/auth/logout', { metodo: 'POST' }).catch(() => {});
    setUsuario(null);
  }

  if (usuario === undefined) return <div className="carregando">Carregando…</div>;

  return (
    <>
      {usuario === null && <TelaAcesso aoEntrar={(dados) => { setBloqueado(false); setUsuario(dados); }} />}
      {usuario && bloqueado && <TelaBloqueio usuario={usuario} aoDesbloquear={() => setBloqueado(false)} aoSair={sair} />}
      {usuario && !bloqueado && (
        <Cofre usuario={usuario} avisar={avisar} tratarErro={tratarErro}
               aoBloquear={() => setBloqueado(true)} aoSair={sair} />
      )}
      {aviso && <div key={aviso.id} className={`aviso aviso-${aviso.tipo}`}>{aviso.texto}</div>}
    </>
  );
}
