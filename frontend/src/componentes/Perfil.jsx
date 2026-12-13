import { useState } from 'react';
import { api } from '../api.js';
import Modal from './Modal.jsx';
import Avatar from './Avatar.jsx';

export default function Perfil({ usuario, aoFechar, aoAtualizar, aoExcluirConta, avisar }) {
  const [perfil, setPerfil] = useState({ nome: usuario.nome, email: usuario.email, senhaAtual: '' });
  const [senhas, setSenhas] = useState({ senhaAtual: '', novaSenha: '', confirmacao: '' });
  const [senhaExclusao, setSenhaExclusao] = useState('');
  const [erro, setErro] = useState({});
  const [trocandoSenha, setTrocandoSenha] = useState(false);
  const trocouEmail = perfil.email.trim().toLowerCase() !== usuario.email;

  async function executar(secao, acao) {
    setErro({});
    try {
      await acao();
    } catch (falha) {
      setErro({ [secao]: falha.message });
    }
  }

  const salvarPerfil = (e) => {
    e.preventDefault();
    executar('perfil', async () => {
      const corpo = { nome: perfil.nome, email: perfil.email, senhaAtual: trocouEmail ? perfil.senhaAtual : null };
      aoAtualizar(await api('/conta', { metodo: 'PUT', corpo }));
      setPerfil({ ...perfil, senhaAtual: '' });
      avisar('Perfil atualizado.');
    });
  };

  const trocarSenha = (e) => {
    e.preventDefault();
    if (senhas.novaSenha !== senhas.confirmacao) return setErro({ senha: 'A confirmação não confere com a nova senha.' });
    setTrocandoSenha(true);
    executar('senha', async () => {
      await api('/conta/senha', { metodo: 'PUT', corpo: { senhaAtual: senhas.senhaAtual, novaSenha: senhas.novaSenha } });
      setSenhas({ senhaAtual: '', novaSenha: '', confirmacao: '' });
      avisar('Senha mestra trocada. Todos os itens foram cifrados de novo.');
    }).finally(() => setTrocandoSenha(false));
  };

  const excluirConta = (e) => {
    e.preventDefault();
    if (!confirm('Excluir sua conta apaga todos os itens e categorias para sempre. Continuar?')) return;
    executar('exclusao', async () => {
      await api('/conta', { metodo: 'DELETE', corpo: { senha: senhaExclusao } });
      aoExcluirConta();
    });
  };

  return (
    <Modal titulo="Meu perfil" aoFechar={aoFechar}>
      <div className="perfil-topo">
        <Avatar nome={perfil.nome || usuario.nome} tamanho={56} />
        <div><strong>{usuario.nome}</strong><small>{usuario.email}</small></div>
      </div>

      <form className="secao" onSubmit={salvarPerfil} autoComplete="off">
        <h3>Dados da conta</h3>
        <label>Nome<input value={perfil.nome} onChange={(e) => setPerfil({ ...perfil, nome: e.target.value })} required maxLength={100} /></label>
        <label>E-mail<input type="email" value={perfil.email} onChange={(e) => setPerfil({ ...perfil, email: e.target.value })} required /></label>
        {trocouEmail && (
          <label>Senha mestra (para confirmar o novo e-mail)
            <input type="password" autoComplete="new-password" value={perfil.senhaAtual} onChange={(e) => setPerfil({ ...perfil, senhaAtual: e.target.value })} required />
          </label>
        )}
        {erro.perfil && <p className="erro">{erro.perfil}</p>}
        <button className="botao-secundario">Salvar dados</button>
      </form>

      <form className="secao" onSubmit={trocarSenha} autoComplete="off">
        <h3>Trocar senha mestra</h3>
        <p className="dica-neutra">Todos os seus itens serão cifrados de novo com a nova chave.</p>
        <label>Senha atual<input type="password" autoComplete="new-password" value={senhas.senhaAtual} onChange={(e) => setSenhas({ ...senhas, senhaAtual: e.target.value })} required /></label>
        <label>Nova senha<input type="password" autoComplete="new-password" minLength={8} value={senhas.novaSenha} onChange={(e) => setSenhas({ ...senhas, novaSenha: e.target.value })} required /></label>
        <label>Confirme a nova senha<input type="password" autoComplete="new-password" value={senhas.confirmacao} onChange={(e) => setSenhas({ ...senhas, confirmacao: e.target.value })} required /></label>
        {erro.senha && <p className="erro">{erro.senha}</p>}
        <button className="botao-secundario" disabled={trocandoSenha}>{trocandoSenha ? 'Recifrando o cofre…' : 'Trocar senha'}</button>
      </form>

      <form className="secao perigo" onSubmit={excluirConta} autoComplete="off">
        <h3>Excluir conta</h3>
        <p className="dica-neutra">Apaga sua conta, itens e categorias. Não tem volta.</p>
        <label>Senha mestra<input type="password" autoComplete="new-password" value={senhaExclusao} onChange={(e) => setSenhaExclusao(e.target.value)} required /></label>
        {erro.exclusao && <p className="erro">{erro.exclusao}</p>}
        <button className="botao-perigo">Excluir minha conta</button>
      </form>
    </Modal>
  );
}
