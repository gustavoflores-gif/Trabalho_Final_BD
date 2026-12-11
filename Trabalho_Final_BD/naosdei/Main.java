import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Types;


public class Main {
        static Scanner keyboard = new Scanner(System.in);
    public static void main(String[] args) {
        boolean continua = true;
        Connection conn = null;
        Statement stmt = null;

        try
        {
            conn = conexao.conectar_banco();
            if (conn != null) System.out.println("Conectado! \n");
            stmt = conn.createStatement();
        } catch  (SQLException e) {
            System.out.println("Não foi possível iniciar!");
            return ;
        } catch(NullPointerException e )
        {
            System.out.println("Não foi possível iniciar!");
            return ;
        }

        while(continua)
        {
                {
                List<String> nomes = new ArrayList<>();
                String tabelaEscolhida = null;
                ResultSetMetaData meta = null;
                int totalColunas = 0;
                ResultSet resultado = null;

                System.out.println("Digite o número correspondente a tabela que deseja ler ou modificar, e 0 para sair");
                    try{
                        ResultSet rs = conn.getMetaData().getTables(null, "trabalho_final", "%", new String[]{"TABLE"});
                        int i = 1;
                        while (rs.next()) 
                        {
                        nomes.add(rs.getString("TABLE_NAME"));
                        System.out.print(i + " - " + rs.getString("TABLE_NAME") + "\n");
                        i++;
                        }
                        System.out.print("\n");

                        if(nomes.isEmpty()) break;
                        int meio = funcoes.interfaceGenericaInt(0, nomes.size(), keyboard);
                        if(meio == 0)
                            {
                                conn.close();
                                return ;
                            }  
                        tabelaEscolhida = nomes.get(meio - 1);
                        
                    }catch(SQLException e)
                    {
                        System.out.println(e.getMessage());
                        break;
                    } 

                    try{
                        resultado = stmt.executeQuery("SELECT * FROM " + tabelaEscolhida);
                        meta = resultado.getMetaData();
                        totalColunas = meta.getColumnCount();

                    } catch(SQLException e) {
                        System.out.println(e.getMessage());
                        break;
                    }

                    System.out.println("Digite o número correspondente a opção desejada: "+"\n"+
                    "1 - Adicionar um registro \n" +
                    "2 - Deletar um registro\n" +
                    "3 - Ler os valores de um atributo em todos os registros\n" +
                    "4 - Ler todos os valores de um registro\n" + 
                    "5 - Atualizar um registro \n" +
                    "6 - voltar \n");

                    switch (funcoes.interfaceGenericaInt(1, 6, keyboard)) {
                        case 1:
                            {
                                //boolean vai = false;
                                String[] valores = new String[totalColunas - 1];
                                StringBuilder adicionar = new StringBuilder("insert into " + tabelaEscolhida + "(" );
                                String[] atributos = funcoes.listarAtributos(meta, totalColunas);
                                ArrayList<Estrangeira> estrangeiras = funcoes.acharFKs(tabelaEscolhida, conn);
                                //PreparedStatement pstmt = null;
                                
                                //do{
                                    for(int i = 1; i < totalColunas; i++)
                                        {
                                            System.out.println(atributos[i] + ": ");
                                            adicionar.append(atributos[i] + ",");
                                            Estrangeira FK = funcoes.compararFK(atributos[i], estrangeiras);
                                            if (FK != null)
                                                {
                                                    funcoes.mostrarOpcoesFK(conn, FK);
                                                }
                                            valores[i - 1] = keyboard.nextLine();
                                        }

                                        adicionar.deleteCharAt(adicionar.length() - 1);
                                        adicionar.append(") values (");

                                        for(int i = 1; i < totalColunas; i++)
                                        {
                                            adicionar.append("?,");
                                        }

                                        adicionar.deleteCharAt(adicionar.length() - 1);
                                        adicionar.append(");");
                                        String comando = adicionar.toString();

                                        try (PreparedStatement pstmt = conn.prepareStatement(comando)) {
                                            for(int i = 1; i < totalColunas; i++)
                                        {
                                            pstmt.setString(i, valores[i - 1]);
                                        }

                                        try
                                        {
                                            int teste = pstmt.executeUpdate();
                                            if (teste != 0) {
                                                System.out.println("\nAdicionado!\n");
                                            }
                                            
                                        }catch(SQLException e)
                                        {
                                            System.out.println(e.getMessage());
                                        }

                                        }catch(SQLException e)
                                    {
                                        System.out.println(e.getMessage());
                                    }    
                            }
                        break;
                    
                        case 2:
                            {
                                ArrayList<String> registros = funcoes.listarRegistros(tabelaEscolhida, stmt);
                                if(registros.isEmpty()) break;
                                System.out.println("Digite o número correspondente ao registro que deseja deletar ou 0 para voltar: \n");
                                for(int i = 0; i < registros.size(); i++)
                                {
                                    System.out.println(registros.get(i));
                                }

                                int ID_registro = funcoes.lerInteiro(keyboard);
                                if(ID_registro == 0)
                                {
                                    break;
                                }

                                try (PreparedStatement pstmt = conn.prepareStatement("delete from " + tabelaEscolhida + " where " + meta.getColumnName(1) + " = ?"))
                                {
                                    pstmt.setInt(1, ID_registro);
                                    int teste = pstmt.executeUpdate();
                                    if (teste != 0) 
                                        {
                                            System.out.println("\nDeletado!\n");
                                        } else {
                                            System.out.println("ID não encontrado");
                                        }
                                }catch(SQLException e)
                                {
                                    System.out.println("Impossível deletar este registro pois ele é referenciado em outra tabela");
                                }
                            }
                        break;

                        case 3:
                            {
                                String[] atributos = funcoes.listarAtributos(meta, totalColunas);

                                System.out.println("Digite o número correspondente ao atributo a ser buscado ou 0 para sair: ");
                                for(int i = 1; i < totalColunas; i++)
                                {
                                    System.out.println(i + " - " + atributos[i]);
                                }
                                System.out.print("\n");

                                try
                                {
                                int intermediario = funcoes.interfaceGenericaInt(0, totalColunas - 1, keyboard);

                                if(intermediario == 0)
                                {
                                    break;
                                }else intermediario += 1;

                                String atributo = meta.getColumnName(intermediario);
                                Estrangeira fk = funcoes.compararFK(atributo, funcoes.acharFKs(tabelaEscolhida, conn));
                                ArrayList<String> lista;

                                    if (fk != null)
                                    {
                                        lista = funcoes.pegarFKs(tabelaEscolhida, conn, atributo, stmt);
                                        if(lista.size() == 0)
                                        {
                                            lista = funcoes.listarRegistrosAtributo(tabelaEscolhida, stmt, atributo);
                                            //System.out.println("Não há registros ");
                                        }
                                    }
                                        
                                    else
                                        lista = funcoes.listarRegistrosAtributo(tabelaEscolhida, stmt, atributo);

                                    for(int i = 0; i < lista.size(); i++)
                                    {
                                        System.out.println(lista.get(i));
                                    }
                                
                                }catch(SQLException e)
                                {
                                    System.out.println(e.getMessage() + "Aqui \n\n");
                                }
                                System.out.print("\n");

                            }
                            break;

                        case 4:
                            {
                                String registros = funcoes.mostrarRegistros(tabelaEscolhida, stmt);
                                if (registros.equals("")) break;
                                System.out.println("Digite o número correspondente ao registro desejado ou 0 para voltar:");
                                System.out.println(registros);
                                int ID_registro = funcoes.lerInteiro(keyboard);


                                System.out.print(funcoes.mostrarRegistro(tabelaEscolhida, stmt, keyboard, false, ID_registro, conn));
                                System.out.print("\n"); 

                            }
                            break;

                        case 5:
                            {
                                StringBuilder atualizar = new StringBuilder("update " + tabelaEscolhida + " set ");
                                System.out.println(funcoes.mostrarRegistros(tabelaEscolhida, stmt)); 
                                System.out.println("Digite o número do registro que deseja alterar");
                                int ID_registro = funcoes.lerInteiro(keyboard);
                                if (ID_registro == 0) break;
                                String registro = funcoes.mostrarRegistro(tabelaEscolhida, stmt, keyboard, true, ID_registro, conn); 
                                if (registro.equals("")) break;
                            
                                boolean vai = true;
                                int intermediario;
                                int vezes = 0;
                                ArrayList<Integer> atributos = new ArrayList<>();
                                ArrayList<String> valores = new ArrayList<>();
                                String valor = "";
                                ArrayList<Estrangeira> estrangeiras = funcoes.acharFKs(tabelaEscolhida, conn);

                                while(vai && vezes < totalColunas)
                                {
                                    System.out.println("Digite o numero correspondente ao atributo que deseja alterar e digite 0 quando terminar: \n" + registro);
                                    vezes++;
                                    intermediario = funcoes.interfaceGenericaInt(0, totalColunas, keyboard);

                                    if (intermediario == 0) {
                                        vai = false;
                                    }
                                        else if(intermediario == 1)
                                    {
                                        System.out.println("Não é possível mudar o ID");
                                    }else if(!atributos.contains(intermediario))
                                        {


                                        System.out.print("Qual o valor? ");
                                        
                                            Estrangeira FK = funcoes.compararFK(funcoes.listarAtributos(meta, totalColunas)[intermediario - 1] ,estrangeiras);
                                            if (FK != null)
                                                {
                                                    System.out.print("\n");
                                                    funcoes.mostrarOpcoesFK(conn, FK);
                                                }
                                        
                                        valor = keyboard.nextLine();
                                        System.out.print("\n");
                                        if(valor.equals(""))
                                        {
                                            System.out.println("Digite alguma alteração\n");
                                        }else{
                                        valores.add(valor);
                                        atualizar.append(funcoes.listarAtributos(meta, totalColunas)[intermediario - 1] + " = ?,");
                                        atributos.add(intermediario);
                                        }

                                    }
                                }

                                    if (valores.isEmpty()) 
                                        {
                                            System.out.println("Nenhuma atualização registrada");
                                        break;
                                        }
                                    atualizar.deleteCharAt(atualizar.length() - 1);
                                    
                                    try {
                                        atualizar.append(" where " + meta.getColumnName(1) + " = " + ID_registro);
                                    }
                                    catch(SQLException e) 
                                    {
                                        System.out.println(e.getMessage() + "1");
                                    }
                                    
                                    String comando = atualizar.toString();

                                        try (PreparedStatement pstmt = conn.prepareStatement(comando)) {

                                            for(int i = 1; i <= valores.size(); i++)
                                                {
                                                    if(valores.get(i - 1).equals("null"))
                                                    {
                                                        pstmt.setNull(i, Types.VARCHAR);
                                                    }

                                                    pstmt.setString(i, valores.get(i - 1));
                                                }

                                        try
                                        {
                                            int teste = pstmt.executeUpdate();
                                            if(teste != 0)
                                                {
                                                    System.out.println("Atualizado!");
                                                } else System.out.println("Não foi possível atualizar");
                                        }catch(SQLException e)
                                        {
                                            System.out.println(e.getMessage() + "2");
                                        }
                                    }catch(SQLException e)
                                            {
                                                System.out.println(e.getMessage() + "3");
                                            }
                                        }
                        break;

                        case 6:
                            break ;
                    }        

                }                    
        }
    }
            
    }