package corbaClient;
import org.omg.CORBA.*;
import org.omg.CosNaming.*;
import org.omg.CosNaming.NamingContextPackage.*;
import corbaBanque.*;
import java.util.Properties;
public class BanqueClient {
    public static void main(String[] args) {
        try {
            // 1️⃣ Configurer ORB
            Properties props = new Properties();
            props.put("org.omg.CORBA.ORBInitialHost", "localhost");
            props.put("org.omg.CORBA.ORBInitialPort", "900");
            ORB orb = ORB.init(args, props);

            // 2️⃣ Récupérer le Naming Service
            org.omg.CORBA.Object objRef = orb.resolve_initial_references("NameService");
            NamingContextExt ncRef = NamingContextExtHelper.narrow(objRef);

            // 3️⃣ Récupérer la référence du service Banque
            IBanqueRemote banque = IBanqueRemoteHelper.narrow(ncRef.resolve_str("Banque"));
            System.out.println("Connexion au service Banque CORBA réussie");

            // --- Créer et utiliser plusieurs comptes ---
            for (int i = 0; i < 3; i++) {
                // 4️⃣ Créer un nouveau compte
                Compte nouveauCompte = new Compte(0, 1000.0f); // code temporaire
                banque.creerCompte(nouveauCompte);             // void
               
                // 5️⃣ Récupérer le vrai code en consultant le dernier compte
                Compte[] comptes = banque.getComptes();
                Compte dernier = comptes[comptes.length - 1];
                int codeCompte = dernier.code;

                System.out.println("\nCompte créé : code=" + codeCompte + ", solde=" + dernier.solde);

                // 6️⃣ Verser de l’argent
                banque.verser(500.0f, codeCompte);
                System.out.println("Versement de 500 sur le compte " + codeCompte);

                // 7️⃣ Retirer de l’argent
                banque.retirer(200.0f, codeCompte);
                System.out.println("Retrait de 200 du compte " + codeCompte);

                // 8️⃣ Consulter le solde
                Compte compteInfo = banque.getCompte(codeCompte);
                if (compteInfo != null && compteInfo.code != -1) {
                    System.out.println("Nouveau solde : " + compteInfo.solde);
                } else {
                    System.out.println("Compte introuvable !");
                }
            }

            // 9️⃣ Lister tous les comptes
            System.out.println("\n--- Liste des comptes existants ---");
            Compte[] tousComptes = banque.getComptes();
            for (Compte c : tousComptes) {
                System.out.println("Code: " + c.code + " | Solde: " + c.solde);
            }

            // 🔟 Conversion DT → EUR
            double euro = banque.conversion(330.0f);
            System.out.println("\n330 DT = " + euro + " EUR");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
