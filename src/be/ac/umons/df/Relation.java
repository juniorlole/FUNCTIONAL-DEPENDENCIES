package be.ac.umons.df;

import be.ac.umons.Utils;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Représente une relation avec ses attributs et ses dépendances fonctionnelles.
 * @author Junior Lole
 */
public class Relation {
	protected String name;
	protected ArrayList<String> names;
	protected ArrayList<Df> df = new ArrayList<Df>();
	public final static Utils utils = new Utils();
	
	/**
	 * Constructeur de la classe Relation.
	 * @param names les noms des attributs de la relation
	 * @param name le nom de la relation
	 */
	public Relation(ArrayList<String> names,String name) {
		this.names = names;
		this.name = name;
	}
	
	/**
	 * Récupère les noms des attributs de la relation.
	 * @return la liste des noms d'attributs
	 */
	public ArrayList<String> getnames() {
		return names;
	}
	
	/**
	 * Récupère le nom de la relation.
	 * @return le nom de la relation
	 */
	public String getname() {
		return name;
	}
	
	/**
	 * Ajoute une dépendance fonctionnelle à la relation.
	 * @param d la dépendance fonctionnelle à ajouter
	 */
	public void adddf(Df d) {
		df.add(d);
	}
	
	/**
	 * Récupère le nom de l'attribut à la position i.
	 * @param i la position de l'attribut
	 * @return le nom de l'attribut à la position i, ou null si l'index est invalide
	 */
	public String get(int i) {
		String res = null;
		try {
			res = names.get(i);
		}catch(IndexOutOfBoundsException e) {
			e.printStackTrace();
			System.err.println(e.getMessage());
		}
		return res;
	}
	
	/**
	 * Retourne une représentation textuelle de la relation avec ses attributs.
	 * @return une chaîne de caractères décrivant la relation
	 */
	public String toString() {
		String a = "L'ensemble d'attributs de  "+name+ " sont :|";
		for(String i:names) {
			a = a+i+"|";
		}
		return a;
	}
	
	/**
	 * Retourne une représentation textuelle de toutes les dépendances fonctionnelles de la relation.
	 * @return une chaîne de caractères listant toutes les dépendances fonctionnelles
	 */
	public String alldf() {
		String dfs = "|";
		for(Df d:df) {
			dfs = dfs+d.toString()+"|";
		}
		return dfs;
	}
	
	/**
	 * Vérifie si la relation est en forme normale de Boyce-Codd (BCNF).
	 * Une relation est en BCNF si pour chaque dépendance fonctionnelle X -> Y, 
	 * X est une super-clé.
	 * @return true si la relation est en BCNF, false sinon
	 */
	public boolean BCNF() {
		boolean bool = true;
		for(Df i : df) {
			if(!equaltoatt(fermetureattribut(i.getX()))) {
				bool = false;
				break;
			}
		}
		return bool;
	}
	
	/**
	 * Calcule l'ensemble des clés candidates de la relation.
	 * @return une liste contenant toutes les clés candidates
	 */
	public ArrayList<ArrayList<String>> keys(){
		ArrayList<ArrayList<String>> keys = new ArrayList<ArrayList<String>>();
		ArrayList<Boolean> bools = new ArrayList<Boolean>();
		for(int i = 0;i < df.size();i++) {
			Df d = df.get(i);
			if (equaltoatt(fermetureattribut(d.getX()))) {
				ArrayList<String> al = new ArrayList<String>(Arrays.asList(d.getX()));
				bools.add(true);
			} else {
				bools.add(false);
			}
		}
		for(int i = 0;i < bools.size();i++){
			if(bools.get(i) == false){
				String[] strs = utils.addattr(names,df.get(i).getX(),df.get(i));
				String[] ref = strs;
				while (bools.get(i) == false) {
					if (equaltoatt(fermetureattribut(ref)) == true) {
						ArrayList<String> key = new ArrayList<String>(Arrays.asList(ref));
						if (utils.redundancy(keys, key) == false) {
							keys.add(key);
						}
						bools.set(i,true);
					} else {
						strs = utils.addattr(names,df.get(i).getX(),df.get(i));
						ref = strs;
					}
				}

			}
		}
		return keys;
	}
	
	/**
	 * Vérifie si la relation est en troisième forme normale (3NF).
	 * Une relation est en 3NF si elle est en BCNF, ou si pour chaque dépendance 
	 * fonctionnelle X -> Y, les attributs de Y appartiennent à une clé candidate.
	 * @return true si la relation est en 3NF, false sinon
	 */
	public boolean NF3() {
		boolean bool = false;
		if(BCNF()) {
			bool = true;
		}
		else {
			bool = false;
			ArrayList<ArrayList<String>> array = keys();
			for(Df d :df){
				ArrayList<String> Y = new ArrayList<String>(Arrays.asList(d.getY()));
				System.out.println(Y);
				for(ArrayList<String> a : array){
					if(a.containsAll(Y) == true){
						bool = true;
						break;
					}
				}
			}
		}
		return bool;

	}
	
	/**
	 * Calcule la fermeture d'un ensemble d'attributs selon les dépendances fonctionnelles.
	 * La fermeture de X, notée X+, est l'ensemble de tous les attributs qui peuvent 
	 * être déterminés fonctionnellement par X.
	 * @param left l'ensemble d'attributs dont on calcule la fermeture
	 * @return la fermeture de l'ensemble d'attributs
	 */
	public ArrayList<String> fermetureattribut(String[] left) {
		ArrayList<String> fermeture = new ArrayList<>();
		for(String i: left) {
			fermeture.add(i);
		}
		ArrayList<Boolean> utilise = new ArrayList<Boolean>();
		for(Df d: df) {
			utilise.add(false);
		}
		for(Df d:df) {
			boolean inclus = true;
			for(String i:d.getX()) {
				if(fermeture.contains(i) == false) {
					inclus = false;
				}
			}
			int pos = df.indexOf(d);
			if(inclus == true && utilise.get(pos) == false ) {
				for(String i:d.getY()) {
					if(fermeture.contains(i) == false) {
						fermeture.add(i);
					}
				}
				utilise.set(pos, true);
			}
		}
		return fermeture;
	}
	
	/**
	 * Vérifie si un ensemble d'attributs est égal à l'ensemble complet des attributs de la relation.
	 * Utilisé pour déterminer si un ensemble d'attributs est une super-clé.
	 * @param att l'ensemble d'attributs à tester
	 * @return true si att contient exactement tous les attributs de la relation, false sinon
	 */
	public boolean equaltoatt(ArrayList<String> att) {
		boolean bool = true;
		if(att.size() == names.size()) {
			for(int i = 0;i < att.size();i++) {
				boolean find = false;
				for(int j = 0;j < att.size();j++) {
					if(att.get(i).equals(names.get(j))) {
						find = true;
					}
				}
				if(find == false) {
					bool = false;
				}
			}
			return bool;
		}
		else {
			return false;
		}
		
	}
	
	/**
	 * Vérifie si une dépendance fonctionnelle est une conséquence logique de l'ensemble 
	 * des dépendances fonctionnelles de la relation.
	 * @param d la dépendance fonctionnelle à tester
	 * @return true si d est une conséquence logique, false sinon
	 */
	public boolean consequencelog(Df d) {
		boolean bool = false;
		String[] X = d.getX();
		String[] Y = d.getY();
		for(Df dfs :df) {
			if(X.equals(dfs.getX()) && Y.equals(dfs.getY())) {
				bool = true;
			}
			else if(X.equals(dfs.getX())) {
				ArrayList<String[]> decompo = dfs.decompoY();
				for(String[] i:decompo) {
					Df depf = new Df(i,Y);
					if(consequencelog(depf) == true) {
						bool = true;
					}
				}
			}
		}
		return bool;
	}
	
	/**
	 * Récupère la liste des dépendances fonctionnelles de la relation.
	 * @return la liste des dépendances fonctionnelles
	 */
	public ArrayList<Df> getDf() {
		return df;
	}
}