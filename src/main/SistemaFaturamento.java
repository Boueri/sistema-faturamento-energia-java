import java.util.ArrayList;
import java.util.Scanner;

// 1. Classe que representa o Cliente e o seu Medidor de Energia
class Consumidor {
    private String idMedidor;
    private String nome;
    private double leituraAnterior; // em kWh
    private double leituraAtual;    // em kWh

    public Consumidor(String idMedidor, String nome, double leituraAnterior) {
        this.idMedidor = idMedidor;
        this.nome = nome;
        this.leituraAnterior = leituraAnterior;
        this.leituraAtual = leituraAnterior; // Começa igual até que uma nova leitura seja feita
    }

    // Getters e Setters
    public String getIdMedidor() { return idMedidor; }
    public String getNome() { return nome; }
    public double getLeituraAnterior() { return leituraAnterior; }
    public double getLeituraAtual() { return leituraAtual; }
    
    public void registrarNovaLeitura(double novaLeitura) {
        this.leituraAnterior = this.leituraAtual;
        this.leituraAtual = novaLeitura;
    }

    // Calcula o consumo do mês atual
    public double calcularConsumo() {
        return this.leituraAtual - this.leituraAnterior;
    }
}

// 2. Classe Principal que gerencia o Faturamento
public class SistemaFaturamento {
    
    // Configurações de Tarifas (Simulando valores reais)
    private static final double VALOR_POR_KWH = 0.65; // R$ 0,65 por kWh
    private static final double IMPOSTO_ICMS = 0.18;  // 18% de ICMS
    private static final double BANDEIRA_VERMELHA_TAXA = 6.50; // Taxa fixa a cada 100 kWh consumidos

    public static void main(String[] args) {
        ArrayList<Consumidor> clientes = new ArrayList<>();
        Scanner scanner = new Scanner(System.in);

        // Clientes para teste inicial (ID do Medidor, Nome, Leitura Inicial de kWh)
        clientes.add(new Consumidor("MED-101", "Joao Silva", 1250.0));
        clientes.add(new Consumidor("MED-202", "Maria Souza", 3400.0));

        while (true) {
            System.out.println("\n===== SISTEMA DE FATURAMENTO DE ELETRICIDADE =====");
            System.out.println("1 - Cadastrar Novo Medidor/Cliente");
            System.out.println("2 - Registrar Leitura Mensal e Gerar Conta");
            System.out.println("3 - Listar Clientes Cadastrados");
            System.out.println("4 - Sair");
            System.out.print("Escolha uma opcao: ");

            int opcao = scanner.nextInt();
            scanner.nextLine(); // Limpar buffer

            if (opcao == 4) {
                System.out.println("Sistema encerrado.");
                break;
            }

            switch (opcao) {
                case 1:
                    // CADASTRAR CLIENTE
                    System.out.print("Digite o codigo do Medidor (ex: MED-303): ");
                    String id = scanner.nextLine();
                    System.out.print("Digite o nome do cliente: ");
                    String nome = scanner.nextLine();
                    System.out.print("Digite a leitura inicial do medidor (kWh): ");
                    double leituraInicial = scanner.nextDouble();

                    clientes.add(new Consumidor(id, nome, leituraInicial));
                    System.out.println("-> Medidor cadastrado com sucesso!");
                    break;

                case 2:
                    // REGISTRAR LEITURA E CALCULAR FATURA
                    System.out.print("Digite o codigo do Medidor do cliente: ");
                    String buscaId = scanner.nextLine();
                    Consumidor clienteEncontrado = null;

                    for (Consumidor c : clientes) {
                        if (c.getIdMedidor().equalsIgnoreCase(buscaId)) {
                            clienteEncontrado = c;
                            break;
                        }
                    }

                    if (clienteEncontrado == null) {
                        System.out.println("-> Medidor nao encontrado!");
                        break;
                    }

                    System.out.println("Cliente: " + clienteEncontrado.getNome());
                    System.out.println("Ultima leitura registrada: " + clienteEncontrado.getLeituraAtual() + " kWh");
                    System.out.print("Digite a NOVA leitura atual do medidor: ");
                    double novaLeitura = scanner.nextDouble();

                    if (novaLeitura < clienteEncontrado.getLeituraAtual()) {
                        System.out.println("-> Erro: A nova leitura nao pode ser menor que a anterior!");
                        break;
                    }

                    // Atualiza os dados do cliente
                    clienteEncontrado.registrarNovaLeitura(novaLeitura);
                    
                    // Realiza os cálculos de faturamento
                    double consumoKwh = clienteEncontrado.calcularConsumo();
                    double custoConsumo = consumoKwh * VALOR_POR_KWH;
                    
                    // LINHA 117 CORRIGIDA: Agora usa 'consumoKwh' corretamente
                    double taxaBandeira = Math.floor(consumoKwh / 100) * BANDEIRA_VERMELHA_TAXA;
                    
                    double subtotal = custoConsumo + taxaBandeira;
                    double valorIcms = subtotal * IMPOSTO_ICMS;
                    double totalAPagar = subtotal + valorIcms;

                    // Exibe a Fatura detalhada na tela
                    System.out.println("\n==============================================");
                    System.out.println("           FATURA DE ENERGIA ELETRICA         ");
                    System.out.println("==============================================");
                    System.out.println("Medidor: " + clienteEncontrado.getIdMedidor());
                    System.out.println("Nome:    " + clienteEncontrado.getNome());
                    System.out.println("----------------------------------------------");
                    System.out.printf("Leitura Anterior: %.1f kWh%n", clienteEncontrado.getLeituraAnterior());
                    System.out.printf("Leitura Atual:    %.1f kWh%n", clienteEncontrado.getLeituraAtual());
                    System.out.printf("Total Consumido:  %.1f kWh%n", consumoKwh);
                    System.out.println("----------------------------------------------");
                    System.out.printf("Custo do Consumo:           R$ %7.2f%n", custoConsumo);
                    System.out.printf("Bandeira Vermelha (Extra):  R$ %7.2f%n", taxaBandeira);
                    System.out.printf("Imposto ICMS (18%%):         R$ %7.2f%n", valorIcms);
                    System.out.println("----------------------------------------------");
                    System.out.printf("TOTAL A PAGAR:              R$ %7.2f%n", totalAPagar);
                    System.out.println("==============================================");
                    break;

                case 3:
                    // LISTAR TODOS OS CLIENTES
                    System.out.println("\n--- MEDIDORES E CLIENTES ATIVOS ---");
                    if (clientes.isEmpty()) {
                        System.out.println("Nenhum cliente cadastrado.");
                    } else {
                        for (Consumidor c : clientes) {
                            System.out.printf("Medidor: %-8s | Cliente: %-15s | Leitura Atual: %.1f kWh%n", 
                                    c.getIdMedidor(), c.getNome(), c.getLeituraAtual());
                        }
                    }
                    break;

                default:
                    System.out.println("Opcao invalida!");
            }
        }
        scanner.close();
    }
}