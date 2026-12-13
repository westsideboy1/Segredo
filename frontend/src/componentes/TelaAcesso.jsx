import { useState } from 'react';
import { api } from '../api.js';

export default function TelaAcesso({ aoEntrar }) {
  const [modo, setModo] = useState('login');
  const [dados, setDados] = useState({ nome: '', email: '', senha: '' });
  const [erro, setErro] = useState('');
  const [enviando, setEnviando] = useState(false);

  const alterar = (campo) => (e) => setDados({ ...dados, [campo]: e.target.value });

  async function enviar(e) {
    e.preventDefault();
    setErro('');
    setEnviando(true);
    try {
      if (modo === 'cadastro') {
        await api('/auth/cadastro', { metodo: 'POST', corpo: dados });
      }
      aoEntrar(await api('/auth/login', { metodo: 'POST', corpo: { email: dados.email, senha: dados.senha } }));
    } catch (falha) {
      setErro(falha.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <main className="tela-central">
      <form className="cartao-acesso" onSubmit={enviar} autoComplete="off">
        <div className="marca grande">🔐 Segredo</div>
        <p className="subtitulo">Seu cofre pessoal de senhas, notas e códigos.</p>
        <div className="abas">
          <button type="button" className={modo === 'login' ? 'ativa' : ''} onClick={() => setModo('login')}>Entrar</button>
          <button type="button" className={modo === 'cadastro' ? 'ativa' : ''} onClick={() => setModo('cadastro')}>Criar conta</button>
        </div>
        {modo === 'cadastro' && (
          <label>Nome<input value={dados.nome} onChange={alterar('nome')} required /></label>
        )}
        <label>E-mail<input type="email" value={dados.email} onChange={alterar('email')} required autoComplete="off" /></label>
        <label>Senha mestra<input type="password" autoComplete="new-password" value={dados.senha} onChange={alterar('senha')} required minLength={modo === 'cadastro' ? 8 : undefined} /></label>
        {modo === 'cadastro' && (
          <p className="dica">A senha mestra também é a chave do seu cofre. Se você esquecê-la, ninguém consegue recuperar seus segredos.</p>
        )}
        {erro && <p className="erro">{erro}</p>}
        <button className="botao-principal" disabled={enviando}>
          {enviando ? 'Aguarde…' : modo === 'login' ? 'Entrar' : 'Criar conta'}
        </button>
      </form>
    </main>
  );
}
