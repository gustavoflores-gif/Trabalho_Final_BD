final class Estrangeira 
{
    String tabelaEstrangeira;
    String colunaEstrangeira;
    String colunaOriginal;

    public Estrangeira(String tabelaEstrangeira, String colunaEstrangeira, String colunaOriginal)
    {
        this.tabelaEstrangeira = tabelaEstrangeira;
        this.colunaEstrangeira = colunaEstrangeira;
        this.colunaOriginal = colunaOriginal;
    }
    
        public String get_tabelaEstrangeira()
    {
        return tabelaEstrangeira;
    }

        public String get_colunaEstrangeira()
    {
        return colunaEstrangeira;
    }

        public String get_colunaOriginal()
    {
        return colunaOriginal;
    }
}