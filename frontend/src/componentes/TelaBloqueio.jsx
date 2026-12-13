import { useState } from 'react';
import { api } from '../api.js';

export default function TelaBloqueio({ usuario, aoDesbloquear, aoSair }) {
  const [senha, setSenha] = useState('');
  const [erro, setErro] = useState('');

  async function desbloquear(e) {
    e.preventDefault();
    try {
      await api('/cofre/desbloquear', { metodo: 'POST', corpo: { senha } });
      aoDesbloquear();
    } catch (falha) {
      if (falha.status === 401 && falha.message !== 'Senha mestra incorreta.') aoSair();
      setErro(falha.message);
      setSenha('');
    }
  }

  return (
    <main className="tela-central">
      <form className="cartao-acesso" onSubmit={desbloquear} autoComplete="off">
        <div className="cadeado">🔒</div>
        <h1>Cofre bloqueado</h1>
        <p className="subtitulo">Olá, {usuario.nome}. Digite sua senha mestra para desbloquear.</p>
        <label>Senha mestra<input type="password" autoComplete="new-password" value={senha} onChange={(e) => setSenha(e.target.value)} autoFocus required /></label>
        {erro && <p className="erro">{erro}</p>}
        <button className="botao-principal">Desbloquear</button>
        <button type="button" className="botao-texto" onClick={aoSair}>Sair da conta</button>
      </form>
    </main>
  );
}
