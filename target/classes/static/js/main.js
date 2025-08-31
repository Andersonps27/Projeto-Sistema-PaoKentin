const PaoKentin = {
    // URLs base das APIs
    API_BASE: '/paokentin',

    // Intervalos de atualização (em milissegundos)
    INTERVALO_ATUALIZACAO_CLIENTE: 10000, // 10 segundos
    INTERVALO_ATUALIZACAO_PADEIRO: 5000,  // 5 segundos

    // Configurações de notificações
    NOTIFICACOES_HABILITADAS: true,

    // Cache para evitar requisições desnecessárias
    cache: {
        ultimaAtualizacao: null,
        fornadas: []
    }
};

/**
 * Formata tempo em minutos para texto legível
 */
function formatarTempo(minutos) {
    if (minutos <= 0) {
        return "Pronto!";
    } else if (minutos === 1) {
        return "1 minuto";
    } else if (minutos < 60) {
        return minutos + " minutos";
    } else {
        const horas = Math.floor(minutos / 60);
        const minutosRestantes = minutos % 60;

        if (minutosRestantes === 0) {
            return horas + "h";
        } else {
            return horas + "h " + minutosRestantes + "m";
        }
    }
}

/**
 * Mostra mensagem de notificação
 */
function mostrarNotificacao(mensagem, tipo = 'info') {
    // Remove notificações anteriores
    const notificacaoAnterior = document.querySelector('.notificacao-flutuante');
    if (notificacaoAnterior) {
        notificacaoAnterior.remove();
    }

    // Cria nova notificação
    const notificacao = document.createElement('div');
    notificacao.className = `notificacao-flutuante alert alert-${tipo}`;
    notificacao.textContent = mensagem;
    notificacao.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        z-index: 1000;
        min-width: 300px;
        animation: slideIn 0.3s ease;
    `;

    document.body.appendChild(notificacao);

    // Remove após 5 segundos
    setTimeout(() => {
        notificacao.style.animation = 'slideOut 0.3s ease';
        setTimeout(() => notificacao.remove(), 300);
    }, 5000);
}

/**
 * Faz requisição AJAX genérica
 */
async function fazerRequisicao(url, opcoes = {}) {
    try {
        const resposta = await fetch(PaoKentin.API_BASE + url, {
            headers: {
                'Content-Type': 'application/json',
                ...opcoes.headers
            },
            ...opcoes
        });

        if (!resposta.ok) {
            throw new Error(`Erro HTTP: ${resposta.status}`);
        }

        return await resposta.json();
    } catch (erro) {
        console.error('Erro na requisição:', erro);
        mostrarNotificacao('Erro de comunicação com o servidor', 'danger');
        throw erro;
    }
}

/**
 * Atualiza a tela do cliente com fornadas em tempo real
 */
async function atualizarTelaCliente() {
    if (!document.body.classList.contains('pagina-cliente')) {
        return;
    }

    try {
        const response = await fetch(PaoKentin.API_BASE + '/cliente/api/fornadas-atualizadas');
        const dados = await response.json();

        atualizarListaFornadas(dados.fornadas);
        atualizarHorario(dados.horarioAtual);
        atualizarEstatisticasRapidas(dados);

        PaoKentin.cache.ultimaAtualizacao = new Date();
    } catch (erro) {
        console.error('Erro ao atualizar fornadas:', erro);
    }
}

/**
 * Atualiza a lista de fornadas na tela
 */
function atualizarListaFornadas(fornadas) {
    const container = document.getElementById('fornadas-container');
    if (!container) return;

    // Limpa container
    container.innerHTML = '';

    if (fornadas.length === 0) {
        container.innerHTML = `
            <div class="card text-center">
                <h3>Nenhuma fornada em preparo</h3>
                <p>No momento não há pães sendo preparados.</p>
                <p><em>Que tal voltar mais tarde?</em></p>
            </div>
        `;
        return;
    }

    // Adiciona cada fornada
    fornadas.forEach(fornada => {
        const cardFornada = criarCardFornada(fornada);
        container.appendChild(cardFornada);
    });

    // Anima entrada dos cards
    container.querySelectorAll('.card').forEach((card, index) => {
        card.style.animationDelay = `${index * 0.1}s`;
        card.classList.add('fade-in');
    });
}

/**
 * Cria um card HTML para uma fornada
 */
function criarCardFornada(fornada) {
    const card = document.createElement('div');
    card.className = 'card fornada-card';
    card.style.borderLeft = `5px solid ${fornada.pao.cor}`;

    const minutosRestantes = calcularMinutosRestantes(fornada.dataPrevisaoFim);
    const statusTexto = obterStatusTexto(fornada.status, minutosRestantes);
    const classeStatus = obterClasseStatus(fornada.status, minutosRestantes);

    card.innerHTML = `
        <div class="card-header">
            <div class="cor-preview" style="background-color: ${fornada.pao.cor}"></div>
            <h3 class="nome-pao">${fornada.pao.nome}</h3>
        </div>
        <div class="card-body">
            <p class="descricao-pao">${fornada.pao.descricao || ''}</p>
            <div class="info-fornada">
                <div class="status-fornada">
                    <span class="status-badge ${classeStatus}">${statusTexto}</span>
                </div>
                <div class="tempo-info">
                    <strong>Tempo de preparo:</strong> ${fornada.pao.tempoPreparo} min<br>
                    <strong>Iniciado às:</strong> ${formatarHorario(fornada.dataInicio)}<br>
                    <strong>Previsão:</strong> ${formatarHorario(fornada.dataPrevisaoFim)}
                </div>
                ${fornada.status === 'EM_PREPARO' ? 
                    `<div class="contador-tempo" data-previsao="${fornada.dataPrevisaoFim}">
                        <div class="tempo-restante ${minutosRestantes <= 5 ? 'urgente' : ''}">
                            ${formatarTempo(minutosRestantes)}
                        </div>
                    </div>` : ''
                }
                ${fornada.observacoes ? 
                    `<div class="observacoes">
                        <em>${fornada.observacoes}</em>
                    </div>` : ''
                }
            </div>
        </div>
    `;

    return card;
}

/**
 * Calcula minutos restantes para uma data/hora
 */
function calcularMinutosRestantes(dataPrevisaoFim) {
    const agora = new Date();
    const previsao = new Date(dataPrevisaoFim);
    const diferencaMs = previsao.getTime() - agora.getTime();
    const minutos = Math.floor(diferencaMs / (1000 * 60));
    return Math.max(0, minutos);
}

/**
 * Obtém texto do status baseado no status e tempo restante
 */
function obterStatusTexto(status, minutosRestantes) {
    switch (status) {
        case 'EM_PREPARO':
            if (minutosRestantes <= 0) {
                return 'Pronto para retirar';
            } else {
                return formatarTempo(minutosRestantes) + ' restantes';
            }
        case 'PRONTO':
            return 'Pronto!';
        case 'RETIRADO':
            return 'Retirado';
        default:
            return status;
    }
}

/**
 * Obtém classe CSS do status
 */
function obterClasseStatus(status, minutosRestantes) {
    switch (status) {
        case 'EM_PREPARO':
            return minutosRestantes <= 5 ? 'status-urgente' : 'status-em-preparo';
        case 'PRONTO':
            return 'status-pronto';
        case 'RETIRADO':
            return 'status-retirado';
        default:
            return 'status-desconhecido';
    }
}

/**
 * Formata data/hora para exibição
 */
function formatarHorario(dataHora) {
    const data = new Date(dataHora);
    return data.toLocaleTimeString('pt-BR', { 
        hour: '2-digit', 
        minute: '2-digit' 
    });
}

/**
 * Atualiza horário atual na tela
 */
function atualizarHorario(horarioAtual) {
    const elementoHorario = document.getElementById('horario-atual');
    if (elementoHorario) {
        elementoHorario.textContent = horarioAtual;
    }
}

/**
 * Atualiza estatísticas rápidas
 */
function atualizarEstatisticasRapidas(dados) {
    const elemEmPreparo = document.getElementById('stat-em-preparo');
    const elemProntas = document.getElementById('stat-prontas');
    const elemTotal = document.getElementById('stat-total');

    if (elemEmPreparo) elemEmPreparo.textContent = dados.emPreparo || 0;
    if (elemProntas) elemProntas.textContent = dados.prontas || 0;
    if (elemTotal) elemTotal.textContent = dados.totalFornadas || 0;
}

/**
 * Função global para marcar fornada como pronta
 */
async function marcarComoPronta(fornadaId) {
    try {
        const response = await fetch(PaoKentin.API_BASE + `/padeiro/marcar-pronta/${fornadaId}`, {
            method: 'POST'
        });

        if (response.ok) {
            mostrarNotificacao('Fornada marcada como pronta!', 'success');
            setTimeout(() => window.location.reload(), 1000);
        } else {
            throw new Error('Erro ao marcar como pronta');
        }
    } catch (erro) {
        console.error('Erro:', erro);
        mostrarNotificacao('Erro ao marcar fornada como pronta', 'danger');
    }
}

/**
 * Função global para marcar fornada como retirada
 */
async function marcarComoRetirada(fornadaId) {
    try {
        const response = await fetch(PaoKentin.API_BASE + `/padeiro/marcar-retirada/${fornadaId}`, {
            method: 'POST'
        });

        if (response.ok) {
            mostrarNotificacao('Fornada marcada como retirada!', 'success');
            setTimeout(() => window.location.reload(), 1000);
        } else {
            throw new Error('Erro ao marcar como retirada');
        }
    } catch (erro) {
        console.error('Erro:', erro);
        mostrarNotificacao('Erro ao marcar fornada como retirada', 'danger');
    }
}

/**
 * Inicializa todas as funcionalidades quando o DOM estiver pronto
 */
document.addEventListener('DOMContentLoaded', function() {
    console.log('Sistema PãoKentin carregado!');

    // Detecta tipo de página
    if (document.body.classList.contains('pagina-cliente')) {
        // Página do cliente
        atualizarTelaCliente();
        setInterval(atualizarTelaCliente, PaoKentin.INTERVALO_ATUALIZACAO_CLIENTE);

    } else if (document.body.classList.contains('pagina-padeiro')) {
        // Página do padeiro
        console.log('Página do padeiro detectada');

    } else if (document.body.classList.contains('pagina-dono')) {
        // Página do dono
        console.log('Página do dono detectada');
    }

    // Funcionalidades gerais
    inicializarComponentesGerais();
});

/**
 * Inicializa componentes gerais (tooltips, modais, etc.)
 */
function inicializarComponentesGerais() {
    // Adiciona confirmação para links/botões de remoção
    document.querySelectorAll('.btn-danger[href*="remover"], .btn-danger[onclick*="remover"]').forEach(botao => {
        botao.addEventListener('click', function(event) {
            if (!confirm('Tem certeza que deseja remover este item?')) {
                event.preventDefault();
                return false;
            }
        });
    });

    // Auto-focus no primeiro campo de formulários
    const primeiroInput = document.querySelector('form input[type="text"], form input[type="number"], form textarea');
    if (primeiroInput) {
        primeiroInput.focus();
    }

    // Adiciona animação de loading para botões de envio
    document.querySelectorAll('form').forEach(form => {
        form.addEventListener('submit', function() {
            const botaoSubmit = form.querySelector('button[type="submit"], input[type="submit"]');
            if (botaoSubmit) {
                botaoSubmit.innerHTML = '<div class="loading"></div> Processando...';
                botaoSubmit.disabled = true;
            }
        });
    });
}

// Disponibiliza funções globalmente para uso em onclick dos templates
window.marcarComoPronta = marcarComoPronta;
window.marcarComoRetirada = marcarComoRetirada;
window.atualizarTelaCliente = atualizarTelaCliente;
