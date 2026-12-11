import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;
import java.sql.Statement;

public final class funcoes {

            public static int interfaceGenericaInt(int minino, int maximo, Scanner keyboard)
        {
            boolean vai = true;
            int escolha = 0;

            do{
                try{
                    escolha = Integer.parseInt(keyboard.nextLine());
                    System.out.print("\n");

                    if(escolha < minino || escolha > maximo)
                    {
                        System.out.println("Digite um dos números listados \n");

                    } else 
                        {
                            vai = false;
                            return escolha;
                        }

                }catch(NumberFormatException e)
                {
                    System.out.println("Digite apenas números");
                }

            }while(vai);

            return escolha;
        }
        
        public static String[] listarAtributos(ResultSetMetaData meta, int totalColunas)
        {
            String[] Atributos = new String[totalColunas];
            try{
                        for(int i = 1; i <= totalColunas; i++)
                            {
                                Atributos[i - 1] = meta.getColumnName(i);
                            }
                    }catch(SQLException e)
                    {
                        System.out.println(e.getMessage());
                        return Atributos;
                    }
            return Atributos;
        }

        public static ArrayList<String> listarRegistros(String tabelaEscolhida, Statement stmt)
        {
            ResultSet resultado = null;
            ResultSetMetaData meta = null;
            int totalColunas = 0;
            ArrayList<String> registros = new ArrayList<>();

            try{
            resultado = stmt.executeQuery("SELECT * FROM " + tabelaEscolhida);
            meta = resultado.getMetaData();
            totalColunas = meta.getColumnCount();     
            }catch(SQLException e)
            {
                System.out.println(e.getMessage());
                return registros;
            }
            
            int index = descobrirColuna(meta, totalColunas, "nome");

            try{
            while(resultado.next())
            {
                    registros.add(resultado.getInt(1) + " - " + resultado.getString(index));
            }
            }catch(SQLException e)
                {
                    System.out.println(e.getMessage());
                }
                if (registros.isEmpty()) {
                    System.out.println("Sem registros cadastrados");
                }
            return registros;
        }

        public static ArrayList<String> listarRegistrosAtributo(String tabelaEscolhida, Statement stmt, String atributo)
        {
            ResultSet resultado = null;
            ResultSetMetaData meta = null;
            int totalColunas = 0;
            ArrayList<String> registros = new ArrayList<>();
            
            try{
            resultado = stmt.executeQuery("SELECT * FROM " + tabelaEscolhida);
            meta = resultado.getMetaData();
            totalColunas = meta.getColumnCount();     
            }catch(SQLException e)
            {
                System.out.println(e.getMessage());
                return registros;
            }
 
            
            int index1 = descobrirColuna(meta, totalColunas, "nome");
            int index2 = descobrirColuna(meta, totalColunas, atributo);

            try{
            while(resultado.next())
            {
                    registros.add(resultado.getInt(1) + " - " + resultado.getString(index1) + " - " + resultado.getString(index2));
            }
            }catch(SQLException e)
                {
                    System.out.println(e.getMessage());
                }
                if (registros.isEmpty()) {
                    System.out.println("Sem registros cadastrados");
                }
            return registros;
        }

        public static String nomeDaFK(Connection conn, Estrangeira fk, String valor)
        {                 

            String comando = "select nome from " + fk.get_tabelaEstrangeira()
                    + " where " + fk.get_colunaEstrangeira() + " = ?";

                                    try (PreparedStatement ps = conn.prepareStatement(comando))
                                    {
                                        ps.setString(1, valor);
                                        try (ResultSet rs = ps.executeQuery())
                                        {
                                            if (rs.next())
                                                return rs.getString("nome");
                                        }
                                    }
                                    catch (SQLException e)
                                    {
                                      return null;  
                                    }
                                return null;  
        }

        public static void mostrarOpcoesFK(Connection conn, Estrangeira fk)
        {
            String comando = "select " + fk.get_colunaEstrangeira() + " as id_ref, nome from "
                        + fk.get_tabelaEstrangeira() + " order by " + fk.get_colunaEstrangeira();

            try (Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(comando))
            {
                while (rs.next())
                    System.out.println(rs.getString("id_ref") + " - " + rs.getString("nome"));
            }
            catch (SQLException e)
            {
                System.out.println("(não foi possível listar as opções)");
            }
        }
        
        
        
        public static int descobrirColuna(ResultSetMetaData meta, int totalColunas, String nomeAtributo)
        {
                try{
                    for(int i = 1; i <= totalColunas; i++)
                        {
                            if(meta.getColumnName(i).equals(nomeAtributo))
                            {
                                return i;
                            }
                        }
                }catch(SQLException e)
                {
                    System.out.println(e.getMessage());
                }catch(NullPointerException e)
                {
                    System.out.println("Essa coluna não tem o atributo nome");
                    //Em todas as colunas, o atributo é "nome", então eu vou testar só nome mesmo por enquanto, se eu resolver mudar, eu mudo aqui.
                }
                return -1;
        }

        public static int lerInteiro(Scanner keyboard)
        {
            int numero = -1;
            boolean para = true;

            do{
                try{
                    numero = Integer.parseInt(keyboard.nextLine());
                    para = false;
                }catch(NumberFormatException e)
                {
                    para = true;
                    System.out.println("Digite apenas números");
                }
            }while(para);

            return numero;
        }

        public static String mostrarRegistros(String tabelaEscolhida, Statement stmt)
        {
            StringBuilder mostrar = new StringBuilder();
            ArrayList<String> registros = funcoes.listarRegistros(tabelaEscolhida, stmt); 

                    if(registros.isEmpty()) return "";
                    for(int i = 0; i < registros.size(); i++)
                    {
                        mostrar.append(registros.get(i) + "\n");
                    }
                String vai = mostrar.toString();
                return vai;
        }

        public static String mostrarRegistro (String tabelaEscolhida, Statement stmt, Scanner keyboard, boolean numeros, int ID_registro, Connection conn)
        {
            StringBuilder adicionar = new StringBuilder();
            ResultSet resultado = null;
            ResultSetMetaData meta = null;
            int totalColunas = 0;

            if(ID_registro == 0)
            {
                return "";
            }

                                try{
                                resultado = stmt.executeQuery("SELECT * FROM " + tabelaEscolhida);
                                meta = resultado.getMetaData();
                                totalColunas = meta.getColumnCount();     
                                }catch(SQLException e)
                                {
                                    System.out.println(e.getMessage());
                                    return "";
                                }

                                //mostrarRegistros(tabelaEscolhida, stmt);


                               System.out.print("\n");

                                try{

                                boolean vai = true;
                                while(vai && resultado.next())
                                {
                                    if(resultado.getInt(1) == ID_registro)
                                    {
                                        vai = false;
                                    }
                                }
                                if(vai)
                                {
                                    System.out.println("ID não encontrado");
                                    return "";
                                }

                                ArrayList<String> valores = new ArrayList<>();
                                ArrayList<String> atributos = new ArrayList<>();
                                ArrayList<Estrangeira> teste = funcoes.acharFKs(tabelaEscolhida, conn);

                                for (int i = 1; i <= totalColunas; i++)
                                {
                                    valores.add(resultado.getString(i));
                                    atributos.add(meta.getColumnName(i));
                                }

                               
                                for (int i = 0; i < totalColunas; i++)
                                {
                                    Estrangeira fk = funcoes.compararFK(atributos.get(i), teste);
                                    if (fk == null) continue;                 

                                    String valorOriginal = valores.get(i);
                                    if (valorOriginal == null)           
                                    {
                                        valores.set(i, "(sem registro)");
                                        continue;
                                    }

                                    String comando = "select nome from " + fk.get_tabelaEstrangeira()
                                                + " where " + fk.get_colunaEstrangeira() + " = ?";

                                    try (PreparedStatement ps = conn.prepareStatement(comando))
                                    {
                                        ps.setString(1, valorOriginal);
                                        try (ResultSet rs = ps.executeQuery())
                                        {
                                            if (rs.next())
                                                valores.set(i, rs.getString("nome") + " (ID: " + valorOriginal + ")");
                                        }
                                    }
                                    catch (SQLException e)
                                    {
                                        
                                    }
                                }
      
                                for (int i = 0; i < totalColunas; i++)
                                {
                                    if (numeros && i == 0) continue;         
                                    if (numeros)
                                        adicionar.append((i + 1) + " - " + atributos.get(i) + " - " + valores.get(i) + "\n");
                                    else
                                        adicionar.append(atributos.get(i) + " - " + valores.get(i) + "\n");
                                }
                            
                                        return adicionar.toString();
                                    }
                                    catch (SQLException e)
                                    {
                                        System.out.println(e.getMessage());
                                    }
                                    return "";
                                }

        public static ArrayList<String> acharPKs(String tabelaEscolhida, Connection conn)
        {
            ArrayList<String> primaryKeys = new ArrayList<>();
            ResultSet rs = null;

            try{
                rs = conn.getMetaData().getPrimaryKeys(null, "trabalho_final", tabelaEscolhida);
            }catch(SQLException e)
            {
                System.out.println(e.getMessage());
                return primaryKeys;
            }

            try{
                while(rs.next()) {
                primaryKeys.add(rs.getString("COLUMN_NAME"));
            }
            }catch(SQLException e)
            {
                System.out.println(e.getMessage()); 
                return primaryKeys;
            }

            return primaryKeys;
        }

        public static ArrayList<Estrangeira> acharFKs(String tabelaEscolhida, Connection conn)
        {
            ArrayList<Estrangeira> estrangeiras = new ArrayList<>();
            ResultSet rs = null;

            try{
                rs = conn.getMetaData().getImportedKeys(null, "trabalho_final", tabelaEscolhida);
            }catch(SQLException e)
            {
                System.out.println(e.getMessage());
                return estrangeiras;
            }

            try{
                while(rs.next()) {
                estrangeiras.add(new Estrangeira(rs.getString("PKTABLE_NAME"),  rs.getString("PKCOLUMN_NAME"),rs.getString("FKCOLUMN_NAME")));
                    //rs.getString("FKCOLUMN_NAME"),rs.getString("PKTABLE_NAME"));
            }
            }catch(SQLException e)
            {
                System.out.println(e.getMessage()); 
                return estrangeiras;
            }

            return estrangeiras;
        }

        public static ArrayList<String> pegarFKs(String tabelaEscolhida, Connection conn, String atributo, Statement stmt)
        {
            ArrayList<Estrangeira> estrangeiras = funcoes.acharFKs(tabelaEscolhida, conn);
            ArrayList<String> valores = new ArrayList<>();
            String outroAtributo = "";
            String tabelaEstrangeira = "";
            if(funcoes.compararFK(atributo, estrangeiras) == null) return null;
            Estrangeira FK = funcoes.compararFK(atributo, estrangeiras);
            
            outroAtributo = FK.get_colunaEstrangeira();
            tabelaEstrangeira = FK.get_tabelaEstrangeira();
            
            ArrayList<String> tabelaEscolhidaPK = funcoes.acharPKs(tabelaEscolhida, conn);
                
            String comando = 
            "select estrangeira.nome as nome_ref, base." + tabelaEscolhidaPK.get(0) + " as id_base, base.nome as nome_base from " + 
            tabelaEscolhida + " base \n" +
            "left join " + tabelaEstrangeira + " estrangeira on base." + atributo + 
            " = estrangeira." + outroAtributo + " \n" +
            "order by base." + tabelaEscolhidaPK.get(0);

            try (ResultSet rs = stmt.executeQuery(comando)) {
                while (rs.next()) {
                    String nomeRef = rs.getString("nome_ref");
                    if (nomeRef == null) nomeRef = "(sem registro)";
                    valores.add(rs.getString("id_base") + " - " + rs.getString("nome_base") + " - " + nomeRef);
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }

            return valores;
        }

        public static Estrangeira compararFK(String atributo, ArrayList<Estrangeira> estrangeiras)
        {
            if(estrangeiras.size() == 0) return null;

            for(int i  = 0; i < estrangeiras.size(); i++)
            {
                if(atributo.equals(estrangeiras.get(i).get_colunaOriginal()))
                {
                    return estrangeiras.get(i);
                }
            }
            return null;
        }
}
