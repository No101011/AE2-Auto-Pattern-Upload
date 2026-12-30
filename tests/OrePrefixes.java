package gregtech.api.enums;
public class OrePrefixes {
    public static final OrePrefixes lens=new OrePrefixes();
    public boolean doGenerateItem(Materials m){
        return !"Iron".equals(m.getDefaultLocalName());
    }
}
