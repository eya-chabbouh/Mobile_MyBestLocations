package eya.chabouh.mybestlocations;

public class Utilities {
    public static final String CHANNEL_ID = "MyBestLocations_ID";
    public static String Request_SMS="BestLocations : Request";
    public  static  String RESPONSE_SMS="BestLocations : Response";
    public  static  String IPSERVEUR="10.0.2.2";
    /**
     * lan: IPV4 ipconfig
     * ipv4 :172.20.10.4
     * emulateur:10.0.2.2
     * Herberger : www.....
     */

    public static  String URL_GET_All_POSITIONS="http://"+IPSERVEUR+"/webServes/getall.php";
    public static  String URL_Add_POSITIONS="http://"+IPSERVEUR+"/webServes/addposition.php";

    public static String URL_UPDATE_POSITIONS ="http://" + IPSERVEUR + "/webServes/updateposition.php";

    public static String URL_DELETE_POSITIONS ="http://" + IPSERVEUR + "/webServes/deleteposition.php";
}
