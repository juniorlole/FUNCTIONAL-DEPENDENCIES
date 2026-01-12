/**
 * Gestionnaire des dépendances fonctionnelles stockées dans la table FuncDep.
 * Permet d'ajouter, vérifier et gérer les dépendances fonctionnelles d'une base de données.
 * @author Junior Lole
 */
package be.ac.umons.sqlDF;
import java.util.ArrayList;

import be.ac.umons.Utils;
import be.ac.umons.df.Df;

public class FuncDepManager {
	Utils u = new Utils();
	private Connect conn;
	private ArrayList<BdRelation> relations;
	
	/**
	 * Constructeur du gestionnaire de dépendances fonctionnelles.
	 * Initialise les relations et attribue les dépendances fonctionnelles aux tables.
	 * @param conn l'objet de connexion à la base de données
	 */
	public FuncDepManager(Connect conn) {
		this.conn = conn;
		update();
		attribuatedf();
		if(get("FuncDep") == null){
			createfuncdep();
		}
	}
	
	/**
	 * Récupère une table à une position donnée.
	 * @param i la position de la table dans la liste
	 * @return la table à la position i
	 */
	public BdRelation get(int i) {
		return relations.get(i);
	}
	
	/**
	 * Récupère une table par son nom.
	 * @param a le nom de la table
	 * @return la table correspondant au nom, ou null si elle n'existe pas
	 */
	public BdRelation get(String a) {

		BdRelation bd = null;
		for(BdRelation i: relations) {
			if(i.getname().equals(a))
				bd = i;
		}
		return bd;
	}
	
	/**
	 * Vérifie si une dépendance fonctionnelle est valide pour une table donnée.
	 * Une dépendance est valide si pour chaque occurrence de X, on a toujours la même valeur de Y.
	 * @param rel le nom de la table
	 * @param df la dépendance fonctionnelle à vérifier
	 * @param b paramètre d'affichage : 1 pour afficher les détails, 0 pour ne rien afficher
	 * @return true si la dépendance est valide, false sinon
	 */
	public boolean verifyfuncdef(String rel, Df df,int b) {
		boolean bool = true;
		if(df.getY().length == 1 && conn.getnames().contains(rel) == true) {
			BdRelation bd = get(rel);
			ArrayList<ArrayList<String>> arr = new ArrayList();
			ArrayList<ArrayList<String>> aa = new ArrayList();
			for(int i = 0;i <bd.getvalue().size();i++) {
				arr.add(bd.get(df.getX(), i));
				aa.add(bd.get(df.getY(), i));
			}
			System.out.println(arr);
			System.out.println(aa);
			for(ArrayList<String> a:arr) {
				int ii = arr.indexOf(a);
				ArrayList<String> lien = aa.get(ii);
				boolean occur = true;
				for(int i =0;i < arr.size();i++) {
					if(arr.get(i).equals(a)) {
						ArrayList<String> li = aa.get(i);
						for(int j = 0;j < lien.size();j++) {
							if(lien.get(j).equals(li.get(j)) == false) {
								occur = false;
								bool = false;
								if(b == 1) {
								System.out.println("La dépendance est invalide car "+lien+" est différent de "+li);
								}
								break;
							}
							
						}
					}
					if(occur == false) {
						break;
					}
				}
				if(occur == false) {
					break;
				}
			}
		}
		else {
			bool = false;
			if(b == 1) {
			System.out.println("Soit le nom de la table n'est pas valide, soit la dépendance fonctionnelle n'est pas correcte");
			}
		}
		return bool;
	}

	/**
	 * Crée la table FuncDep dans la base de données et met à jour la liste des tables.
	 */
	public void createfuncdep() {
		conn.createfuncdep();
		update();
	}
	
	/**
	 * Met à jour la liste des tables en récupérant toutes les tables de la base de données.
	 */
	private void update() {
		relations = new ArrayList<BdRelation>();
		for(int i = 0;i < conn.getnames().size();i++) {
			relations.add(conn.createtable(i));
		}
	}
	
	/**
	 * Affiche le contenu de la table FuncDep.
	 */
	public void printFuncdep() {
		BdRelation funcdep = get("FuncDep");
		funcdep.affiche();	
	}
	
	/**
	 * Récupère une dépendance fonctionnelle à partir d'une ligne de la table FuncDep.
	 * @param i la position de la ligne dans FuncDep
	 * @return la dépendance fonctionnelle correspondante
	 */
	public Df df(int i) {
		Df df;
		BdRelation funcdep = get("FuncDep");
		ArrayList<String> arr = funcdep.gettuple(i);
		String a = arr.get(1);
		String b = arr.get(2);
		ArrayList<String> X = new ArrayList<>();
		int k = 0;
		boolean espace = false;
		String[] x = a.split(" ");
		df = new Df(x,new String[]{b});
		return df;
	}
	
	/**
	 * Attribue les dépendances fonctionnelles de la table FuncDep aux tables correspondantes.
	 */
	public void attribuatedf() {
		BdRelation funcdep = get("FuncDep");
		for(int i = 0;i < funcdep.getvalue().size();i++) {
			BdRelation bd = get((String) funcdep.gettuple(i).get(0));
			Df d = df(i);
			bd.adddf(d);
		}
	}
	
	/**
	 * Récupère la liste de toutes les tables (BdRelation) chargées.
	 * @return la liste des tables
	 */
	public ArrayList<BdRelation> getrels(){
		return relations;
	}
	
	/**
	 * Affiche toutes les tables de la base de données, sauf FuncDep.
	 */
	public void print() {
		for(BdRelation i : relations) {
			if(i.getname().equals("FuncDep") == false) {
				i.affiche();
			}
		}
	}
	
	/**
	 * Ajoute une dépendance fonctionnelle à la table FuncDep et met à jour les tables.
	 * @param rel le nom de la table concernée
	 * @param df la dépendance fonctionnelle à ajouter
	 */
	public void adddf(String rel,Df df) {
		conn.addDF(df, rel);
		update();
	}
	
	/**
	 * Supprime les dépendances fonctionnelles invalides de la table FuncDep.
	 * Parcourt toutes les dépendances et retire celles qui ne sont pas valides.
	 */
	public void removebaddf() {
		BdRelation d = get("FuncDep");
		ArrayList<ArrayList<String>> arr = d.getvalue();
		for(int i = 0;i < d.getvalue().size();i++) {
			Df df = df(i);
			boolean bool = verifyfuncdef(arr.get(i).get(0),df,0);
			if(bool == false) {
					conn.remove(df, arr.get(i).get(0));
			}
		}
		System.out.println("Certaines dépendances fonctionnelles invalides ont peut-être été supprimées");
		update();
	}

	/**
	 * Vérifie si une table est en troisième forme normale (3NF).
	 * @param i la position de la table
	 * @return true si la table est en 3NF, false sinon
	 */
	public boolean NF3(int i){
		boolean b = get(i).NF3();
		return b;
	}

	/**
	 * Affiche les clés candidates d'une table.
	 * @param i la position de la table
	 */
	public void keys(int i){
		System.out.println("Key : "+get(i).keys());
	}

	/**
	 * Recherche et ajoute automatiquement toutes les dépendances fonctionnelles valides 
	 * d'une table dans FuncDep (méthode expérimentale).
	 * @param i la position de la table
	 */
	public void findalldf(int i){
		boolean finish = false;
		BdRelation rel = get(i);
		int size =rel.getnames().size();
		ArrayList<String> gauch = new ArrayList<String>();
		while(size > 0) {
			for (int a = 0; a < rel.getnames().size(); a++) {
				for (int b = 0; b < rel.getnames().size(); b++) {
					if (rel.getnames().get(a) != rel.getnames().get(b)) {
						Df df = new Df(rel.getnames().get(a), rel.getnames().get(b));
						boolean bol = verifyfuncdef(rel.getname(), df, 0);
						if (bol == true) {
							adddf(rel.getname(), df);
						}
					}
				}
			}
			size--;
		}
	}
}