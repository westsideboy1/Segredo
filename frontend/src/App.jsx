import { useCallback, useEffect, useState } from 'react';
import { api } from './api.js';
import { useTema } from './util/tema.js';
import TelaAcesso from './componentes/TelaAcesso.jsx';
import TelaBloqueio from './componentes/TelaBloqueio.jsx';
import Cofre from './componentes/Cofre.jsx';

export default function App() {
  const [usuario, setUsuario] = useState(undefined);
  const [bloqueado, setBloqueado] = useState(false);
  const [aviso, setAviso] = useState(null);
  const [tema, alternarTema] = useTema();

  useEffect(() => {
    api('/auth/eu')
      .then(async (dados) => {
        const estado = await api('/cofre/estado');
        setBloqueado(estado.bloqueado);
        setUsuario(dados);
      })
      .catch(() => setUsuario(null));
  }, []);

  const avisar = useCallback((texto, tipo = 'ok') => setAviso({ texto, tipo, id: Date.now() }), []);

  useEffect(() => {
    if (!aviso) return;
    const temporizador = setTimeout(() => setAviso(null), 3500);
    return () => clearTimeout(temporizador);
  }, [aviso]);

  const tratarErro = useCallback((erro) => {
    if (erro.status === 401) setUsuario(null);
    else if (erro.status === 423) setBloqueado(true);
    else avisar(erro.message, 'erro');
  }, [avisar]);

  const sair = useCallback(async () => {
    await api('/auth/logout', { metodo: 'POST' }).catch(() => {});
    setUsuario(null);
  }, []);

  if (usuario === undefined) return <div className="carregando"><span className="girando" /></div>;

  return (
    <>
      {usuario === null && <TelaAcesso aoEntrar={(dados) => { setBloqueado(false); setUsuario(dados); }} />}
      {usuario && bloqueado && <TelaBloqueio usuario={usuario} aoDesbloquear={() => setBloqueado(false)} aoSair={sair} />}
      {usuario && !bloqueado && (
        <Cofre usuario={usuario} setUsuario={setUsuario} avisar={avisar} tratarErro={tratarErro}
               tema={tema} alternarTema={alternarTema}
               aoBloquear={() => setBloqueado(true)} aoSair={sair} aoExcluirConta={() => setUsuario(null)} />
      )}
      {aviso && <div key={aviso.id} className={`aviso aviso-${aviso.tipo}`} role="status">{aviso.texto}</div>}
    </>
  );
}
