/*package be.ac.umons;
import java.util.*;
import be.ac.umons.df.*;
import be.ac.umons.sqlDF.*;

public class Main {
	public static Connect con;
	public static FuncDepManager func;
	public static Relation relation;
	public static void  main(String[] args) {
		ArrayList<String> a = new ArrayList();
		a.add("A");
		a.add("B");
		a.add("C");
		a.add("D");
		a.add("E");
		relation = new Relation(a,"Junior");
		String[] s = new String[3];
		s[0] = "B";
		s[1] = "C";
		s[2] = "D";
		Df d = new Df("A", s);
		Df d1 = new Df(new String[]{"B", "C"}, new String[]{"A", "D"});
		relation.adddf(d);
		relation.adddf(d1);
		System.out.println(relation.fermetureattribut(new String[]{"A","E"}));
		relation.keys();
		System.out.println(relation.NF3());



	}

}*/

package be.ac.umons;
import java.util.*;
import be.ac.umons.df.*;
import be.ac.umons.sqlDF.*;

/**
 * Classe principale de l'application de vérification des dépendances fonctionnelles et des formes normales.
 * Cette application permet de travailler avec ou sans base de données SQLite.
 * @author Junior Lole
 */
public class Main {
	public static Connect con;
	public static FuncDepManager func;
	public static Relation relation;
	
	public static void  main(String[] args) {
		presentation();
		Menue(choice());
	}
	
	/**
	 * Demande à l'utilisateur d'entrer un attribut et l'ajoute à la liste.
	 * @param name la liste où on ajoute les attributs
	 */
	private static void Relation(ArrayList<String> name) {
		Scanner scan = new Scanner(System.in);
		System.out.println("entrer un attribut");
		String att = scan.nextLine();
		name.add(att);
	}
	
	/**
	 * Demande à l'utilisateur de faire un choix numérique.
	 * @return le nombre entré par l'utilisateur
	 */
	private static int choice() {
		System.out.println("\nMAKE SOME CHOICE");
		Scanner scan = new Scanner(System.in);
		int i  = 0;
		try {
			i = scan.nextInt();
		}catch(InputMismatchException e) {
			i = choice();
		}
		return i;
	}
	
	/**
	 * Affiche le message de présentation de l'application.
	 */
	public static void presentation() {
		System.out.println("WELCOME TO THE APPLICATION MADE BY      JUNIOR LOLE                 AND                        GUILLAUME CARDINAL");
		System.out.println("TU VEUX FAIRE AVEC LES BASES DE DONNEES(WRITE 1 AND PRESS ENTER) OR OU JUSTE AVEC UN ENSEMBLE DE RELATIONS(WRITE 2 AND PRESS ENTER)  ?\n");
	}
	
	/**
	 * Menu principal permettant de choisir entre le mode base de données ou le mode relation simple.
	 * @param i le choix de l'utilisateur : 1 pour le mode base de données, 2 pour le mode sans base de données
	 */
	public static void Menue(int i) {
		if(i == 1) {
			boolean phase1 = false;
			try {
				System.out.println("oubliez pas que vous entrez n'importe quel nom ca cree un fichier si ca n'existe pas et si ca existe ca se connecte dans la base de donnee et si vous entrer un fichier qui n'est pas une base de donnee eh ben");
				Scanner scan = new Scanner(System.in);
				String str = scan.nextLine();
				con = new Connect(str);
				System.out.println("Veuillez patienter");
				func = new FuncDepManager(con);
				func.print();
				BdRelation funcdep = func.get("FuncDep");
				phase1 = true;
			}catch(IllegalArgumentException e) {
				if(func.getrels().size() ==0) {
					System.out.println("IL N'Y A RIEN DANS LA BASE DE DONNEE\n");
					System.out.println("CETTE APPLICATION EST CHARGEE DE VERIFIER DES DEPENDANCES FONCTIONNELLES PAS DE CREER DES TABLES\nSI VOUS VOULEZ ECRIRE DES TABLES NOUS VOUS CONSEILLONS D'UTILISER DB BROWSER FOR SQLITE UN EXCELLENT OUTIL\n");
					phase1 = false;
				}
				else {
					System.out.println("IL Y'A UN PROBLEME YA PAS DE FUNCDEP FAUT AJOUTER LES  DEPENDANCES FONCTIONNELLES");
					ArrayList<String> rel = new ArrayList<String>();
					ArrayList<Df> d = new ArrayList<Df>();
					adddf(rel,d);
					phase1 = true;
				}
			}
			catch(NullPointerException e) {
				e.printStackTrace();
				System.out.println(e.getMessage());
				Menue(2);
			}
			if(phase1 ==true) {
				System.out.println("LA BASE DE DONNEE EST ENTREE ET MAINTENANT QUE VEUX TU FAIRE ? ");
				options1();
			}
			else {
				System.out.println("POUR NOUS FAIRE EXCUSER VOUS ETES BASCULE DANS L'OPTION SANS BASE DE DONNEE\n");
				Menue(2);
			}
		}
		else if(i == 2) {
			System.out.println("ENTREZ LE NOM DE LA RELATION \n");
			Scanner scan = new Scanner(System.in);
			String rel = scan.nextLine();
			ArrayList<String> arr = new ArrayList<>();
			System.out.println("COMBIEN D'ATTRIBUTS ?");
			int e = choice();
			for(int o = 0;o <e;o++) {
				Relation(arr);
			}
			relation = new Relation(arr,rel);
			System.out.println(arr);
			System.out.println("MAINTENANT C'EST LE MOMENT POUR ENTRER LES DEPENDANCES FONCTIONNELLES");
			boolean finished = false;
			while(finished == false) {
				Df d = createDF();
				while(verify(d,relation) == false) {
					System.out.println("CE N'EST PAS UNE BONNE DF");
					d = createDF();
				}
				relation.adddf(d);
				System.out.println("FINI(1) OU TU VEUX CONTINUER(autre nombre)");
				int choix = choice();
				if(choix == 1)
					finished = true;
			}
			System.out.println(relation);
			System.out.println("Et les dépendances fonctionnelles"+relation.alldf());

			System.out.println("C'EST PENIBLE NOUS LE SAVONS");
			System.out.println("TU VEUX FAIRE QUOI MAINTENANT");
			options2();
		}
		else {
			Menue(choice());
		}
	}
	
	/**
	 * Crée une dépendance fonctionnelle à partir des entrées de l'utilisateur.
	 * @return la dépendance fonctionnelle créée
	 */
	private static Df createDF() {
		System.out.println("IL FAUT METTRE DES ESPACES ENTRE ATTRIBUT POUR LES DELIMITER");
		System.out.println("SI VOUS UTILISEZ UNE BASE DE DONNEE VEUILLEZ ENTRER UN NOM D'ATTRIBUT PAR LIGNE CAR CE SONT LES REGLES\n");
		System.out.println("Partie de gauche de la DF");
		Scanner scan = new Scanner(System.in);
		String gauche= scan.nextLine();
		String X[] = gauche.split(" ");
		System.out.println("Partie de droite de la DF");
		String droite= scan.nextLine();
		String Y[] = droite.split(" ");
		Df d= new Df(X,Y);
		return d;
	}
	
	/**
	 * Recueille un ensemble de dépendances fonctionnelles et les relations correspondantes.
	 * @param rel la liste des noms de relations
	 * @param d la liste des dépendances fonctionnelles
	 */
	private static void adddf(ArrayList<String> rel,ArrayList<Df> d) {
		System.out.println("veuillez entrer des dépendances fonctionnelles, vous en voulez combien ?");
		int ch = choice();
		int a = 0;
		while(a < ch) {
			System.out.println("entrez le nom d'une relation");
			Scanner scan = new Scanner(System.in);
			String i = scan.nextLine();
			rel.add(i);
			Df df = createDF();
			d.add(df);
			a++;
		}
		System.out.println(rel);
		System.out.println(d);
		System.out.println("on vérifie les dépendances fonctionnelles");
		for(int o = 0;o < rel.size();o++) {
			boolean bool = func.verifyfuncdef(rel.get(o), d.get(o),1);
			if( bool == true) {
				func.adddf(rel.get(o), d.get(o));
			}
		}
	}

	/**
	 * Gère les actions du menu pour le mode base de données.
	 * @param i le choix de l'utilisateur
	 */
	private static void option1(int i) {
		if(i == 1) {
			System.out.println("VOICI LES DF");
			BdRelation bd = func.get("FuncDep");
			for(int o = 0;o < bd.getvalue().size();o++) {
				System.out.print("table_name:"+bd.gettuple(o).get(0)+" ");
				System.out.println(func.df(o));
			}
			System.out.println(func.get("tabe").getDf());
			options1();
		}else if(i == 2) {
			ArrayList<String> rel = new ArrayList<>();
			ArrayList<Df> d = new ArrayList<>();
			adddf(rel,d);
			options1();
		}else if(i == 3) {
			func.attribuatedf();
			System.out.println("VEUILLEZ ENTRER LE NOM DE LA TABLE A VERIFIER");
			Scanner scan = new Scanner(System.in);
			String tablename = scan.nextLine();
			BdRelation table = func.get(tablename);
			if(table.BCNF() == true) {
				System.out.println("SELON LA TABLE FUNCDEP ...");
				System.out.println("C'EST EN BCNF DONC EN 3NF AUSSI\n");
			}
			else {
				System.out.println("SELON LA TABLE FUNCDEP ....");
				System.out.println("CE N'EST PAS EN BCNF\n");
			}
			options1();
		}else if(i == 4) {
			System.out.println("VEUILLEZ ENTRER LE NOM DE LA TABLE A VERIFIER");
			System.out.println("VOICI LES TABLES:");
			printtabs();
			System.out.println("CHOISISSEZ LA TABLE A AFFICHER SI C'EST 3NF OU PAS");
			int choice = choice();
			boolean boo = func.NF3(choice);
			if(boo == true){
				System.out.println("SELON FUNCDEP ....");
				System.out.println("LA TABLE "+func.get(choice).getname()+ " EST EN 3NF" );
			}
			else{
				System.out.println("SELON FUNCDEP ....\n");
				System.out.println("LA TABLE "+func.get(choice).getname()+" N'EST PAS EN 3NF\n");
				System.out.println("VOULEZ-VOUS FAIRE UNE DECOMPOSITION ?\nECRIVEZ 0 POUR OUI ET TOUT AUTRE CHIFFRE POUR NON");
				int oui = choice();
				if(oui == 0){
					decompo3nf(choice);
				}
			}
			options1();
		}
		else if(i == 5){
			System.out.println("VOICI LES TABLES:");
			printtabs();
			System.out.println("CHOISISSEZ LA TABLE DONT VOUS VOULEZ AFFICHER LES CLES");
			func.keys(choice());
			options1();
		}else if(i == 6) {
			System.out.println("BON C'EST FINI MERCI POUR TOUT");
		}
	}

	/**
	 * Gère les actions du menu pour le mode sans base de données.
	 * @param i le choix de l'utilisateur
	 */
	private static void option2(int i) {
		if(i == 1) {
			System.out.println("POUR QUEL ATTRIBUT DANS L'ENSEMBLE DE DEPENDANCES ?"+ relation.alldf());
			System.out.println("ENTREZ LA POSITION DE LA DEPENDANCE FONCTIONNELLE ET ON REGARDE LA FERMETURE D'ATTRIBUT DE LA PARTIE GAUCHE DE LA DF ON COMMENCE PAR 0");
			int choice = choice();
			try {
				ArrayList<String> arr = relation.fermetureattribut(relation.getDf().get(choice).getX());
				System.out.println(arr);
				System.out.println("CONTINUER(1)?");
				if(choice() == 1) {
					option2(1);
				}
				else {
					options2();
				}
			}catch(IndexOutOfBoundsException e) {
				option2(1);
			}
		}else if(i == 2) {
			boolean bool = relation.BCNF();
			if(bool == true) {
				System.out.println("C'EST EN BCNF\n");
			}
			options2();

		}else if(i == 3) {
			System.out.println("CREEZ UNE DEPENDANCE AVEC L'ENSEMBLE D'ATTRIBUTS QUE VOUS AVEZ ENTRES");
			Df d = createDF();
			while(verify(d,relation) == false) {
				System.out.println("CE N'EST PAS UNE BONNE DF");
				d = createDF();
			}
			if(relation.consequencelog(d) == true) {
				System.out.println("C'EST UNE CONSEQUENCE LOGIQUE DE L'ENSEMBLE DES DEPENDANCES FONCTIONNELLES");
			}
			else {
				System.out.println("CE N'EST PAS UNE CONSEQUENCE LOGIQUE");
			}
			System.out.println("CONTINUER(1)?");
			if(choice() == 1) {
				option2(3);
			}
			else {
				options2();
			}


		}
		else if (i == 4){
			System.out.println(relation.keys());
			options2();
		} else if(i == 5) {
			Menue(1);
		}else if(i == 6) {
			System.out.println("BON C'EST LA FIN MERCI POUR TOUT");
		}
	}
	
	/**
	 * Affiche les options disponibles pour le mode base de données.
	 */
	private static void options1() {
		System.out.println("LES OPTIONS :");
		System.out.println("(1) VOIR LES DEPENDANCES FONCTIONNELLES\n"
				+ "(2) AJOUTER UN ENSEMBLE DE DF\n"
				+ "(3) VERIFICATION BCNF DES TABLES\n"
				+ "(4) VERIFICATION 3NF DES TABLES\n"
				+ "(5) AFFICHER LES CLES\n"
				+ "(6) QUITTER\n");
		option1(choice());
	}
	
	/**
	 * Affiche les options disponibles pour le mode sans base de données.
	 */
	private static void options2() {
		System.out.println("(1) FERMETURE D'ATTRIBUT\n"
				+ "(2)BCNF OU PAS\n"
				+ "(3)TESTER DES CONSEQUENCES LOGIQUES DE L'ENSEMBLE DES DF : INVENTEZ DES DF ET ON REGARDE SI C'EST UNE CONSEQUENCE LOGIQUE DE L'ENSEMBLE DES DF\n"
				+ "(4)AFFICHER LES CLES\n"
				+ "(5)CHANGER DE MODE\n"
				+ "(6) QUITTER\n");
		option2(choice());
	}
	
	/**
	 * Vérifie si une dépendance fonctionnelle est valide pour une relation donnée.
	 * @param d la dépendance fonctionnelle à vérifier
	 * @param rel la relation
	 * @return true si tous les attributs de la DF sont inclus dans la relation, false sinon
	 */
	private static boolean verify(Df d,Relation rel){
		boolean X = true;
		boolean Y = true;
		for(String j :d.getX()) {
			if(relation.getnames().contains(j) == false)
				X = false;
		}
		for(String j:d.getY()) {
			if(relation.getnames().contains(j) == false)
				Y = false;
		}
		return (X && Y);
	}

	/**
	 * Affiche la liste de toutes les tables disponibles.
	 */
	private static void printtabs(){
		for(int i = 0;i < func.getrels().size();i++){
			System.out.println(func.get(i).getname()+" ( "+i+" ) ");
		}
	}

	/**
	 * Effectue une décomposition en 3NF d'une table et crée une nouvelle base de données avec les tables décomposées.
	 * @param i la position de la table à décomposer
	 */
	private static void decompo3nf(int i){
		System.out.println("ENTREZ LE NOM DE LA NOUVELLE BASE DE DONNEES EX :filo.db");
		Scanner scan = new Scanner(System.in);
		String str = scan.nextLine();
		Connect connec = new Connect(str);
		BdRelation bd = func.get(i);
		ArrayList<ArrayList<String>> key = bd.keys();

		BdRelation rel = new BdRelation(key.get(0),"key");
		addtuple(bd,rel);
		connec.add(bd);
		ArrayList<Df> dfs = bd.getDf();

		int n = 1;

		for(Df df : dfs){
			String[] result = new String[df.getX().length+df.getY().length];
			System.arraycopy(df.getX(), 0, result, 0, df.getX().length);
			System.arraycopy(df.getY(), 0, result, df.getX().length, df.getY().length);
			ArrayList<String> array = new ArrayList<String>(Arrays.asList(result));
			BdRelation E = new BdRelation(array, new String("name"+n));
			addtuple(bd, E);
			connec.add(E);
			n++;
		}


	}
	
	/**
	 * Copie les tuples d'une table source vers une table de destination.
	 * @param src la table source
	 * @param dst la table de destination
	 */
	private static void addtuple(BdRelation src, BdRelation dst){
		ArrayList<String> names = dst.getnames();
		ArrayList<ArrayList<String>> arr = src.getvalue();
		int size = arr.size();
		for(int i =0;i < size;i++){
			ArrayList<String> ntuple = new ArrayList<String>();
			for(String name:names){
				int a =  src.getnames().indexOf(name);
				ArrayList<String> tuple = arr.get(i);
				ntuple.add(tuple.get(a));
			}
			dst.add(ntuple);
		}
	}
}