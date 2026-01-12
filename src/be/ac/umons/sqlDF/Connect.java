/**
 * Classe permettant la connexion et l'interaction avec une base de données SQLite.
 * @author Junior Lole
 */
package be.ac.umons.sqlDF;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import be.ac.umons.df.Df;

public class Connect {
	private Connection conn;
	private DatabaseMetaData dmd;
	private ArrayList<String> tablenames;
	private String path;
	
	/**
	 * Constructeur qui établit la connexion à la base de données.
	 * Si la base de données n'existe pas, elle est créée automatiquement.
	 * @param path le chemin vers le fichier de base de données SQLite
	 */
	public Connect(String path) {
		try {
			Class.forName("org.sqlite.JDBC");
			conn = DriverManager.getConnection("jdbc:sqlite:"+path);
			this.path = path;
			dmd = conn.getMetaData();
			tablenames = gettablesname();
		} catch (SQLException e) {
			e.printStackTrace();
			System.err.println(e.getMessage());
		}catch(IllegalArgumentException e) {
			e.printStackTrace();
			System.err.println(e.getMessage());
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}finally {
			if(conn == null) {
				close();
			}
		}
	}
	
	/**
	 * Récupère l'objet Connection pour accéder à la base de données.
	 * @return l'objet Connection
	 */
	public Connection getconnection() {
		return conn;
	}
	
	/**
	 * Récupère les noms de toutes les tables présentes dans la base de données.
	 * @return une liste contenant les noms de toutes les tables
	 */
	private ArrayList<String> gettablesname() {
		ArrayList<String> name = new ArrayList<String>(); 
		try {
			ResultSet result = dmd.getTables(null, null, null, new String[]{"TABLE"});
			while(result.next()) {
				name.add(result.getString("TABLE_NAME"));
			}
		}catch(NullPointerException e) {
			e.printStackTrace();
			System.err.println(e.getMessage());
		} catch (SQLException e) {
			e.printStackTrace();
			System.err.println(e.getMessage());
		}
		return name;
	}
	
	/**
	 * Récupère les noms des attributs (colonnes) d'une table spécifique.
	 * @param i la position de la table dans la liste des noms de tables
	 * @return une liste contenant les noms des attributs de la table
	 */
	public ArrayList<String> getattribute(int i) {
		ArrayList<String> colname = new ArrayList<String>();
		try {
			Statement stmt = conn.createStatement();
			ResultSet result = stmt.executeQuery("SELECT * FROM "+tablenames.get(i));
			ResultSetMetaData rsmd= result.getMetaData();
			int nbCols = rsmd.getColumnCount();
			for(int a = 1;a <= nbCols;a++) {
				String name = rsmd.getColumnName(a);
				colname.add(name);
			}
	        result.close();
		} catch (SQLException e) {
			e.printStackTrace();
			
		}
		return colname;
	}
	
	/**
	 * Crée un objet BdRelation représentant une table de la base de données avec toutes ses données.
	 * @param i la position de la table dans la liste des noms de tables
	 * @return un objet BdRelation contenant la structure et les données de la table
	 */
	public BdRelation createtable(int i) {
		Statement stmnt;
		BdRelation table = null;
		try {
			stmnt = conn.createStatement();
			ArrayList<String> attribute = getattribute(i);
			table = new BdRelation(attribute,tablenames.get(i));
			ResultSet result = stmnt.executeQuery("SELECT *"+" FROM "+tablenames.get(i));
			ResultSetMetaData rsmd = result.getMetaData();
			int nbcol =rsmd.getColumnCount();
			while(result.next()) {
				ArrayList<String> col = new ArrayList<String>();
				for(int b = 0;b < nbcol;b++) {
					col.add(result.getObject(b+1).toString());
				}
				table.add(col);
			}
		} catch (SQLException e) {
			e.printStackTrace();
			System.err.println("Échec de création de la table");
		}
		return table;
	}
	
	/**
	 * Récupère la liste des noms de toutes les tables de la base de données.
	 * @return la liste des noms de tables
	 */
	public ArrayList<String> getnames(){
		return tablenames;
	}
	
	/**
	 * Ferme la connexion à la base de données.
	 */
	public void close() {
		try {
			conn.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Crée la table FuncDep dans la base de données si elle n'existe pas déjà.
	 * Cette table stocke les dépendances fonctionnelles sous forme de triplets 
	 * (nom_table, partie_gauche, partie_droite).
	 */
	public void createfuncdep() {
		String sql = "CREATE TABLE IF NOT EXISTS FuncDep(\n"
                + "    table_name TEXT NOT NULL,\n"
                + "    lhs TEXT NOT NULL,\n"
                + "    rhs TEXT NOT NULL\n"
                + ");";
		try {
			Statement stmt = conn.createStatement();
			stmt.execute(sql);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Ajoute une dépendance fonctionnelle dans la table FuncDep.
	 * Note : seules les dépendances avec un seul attribut à droite sont acceptées.
	 * @param df la dépendance fonctionnelle à ajouter
	 * @param rel le nom de la table concernée par cette dépendance
	 */
	public void addDF(Df df,String rel) {
		ArrayList<ArrayList> j = new ArrayList();
		if(df.getY().length == 1) {
			try {
				String X = "";
				if(df.getX().length == 1) {
					X = df.getX()[0];
				}
				else {
					for(int i = 0;i < df.getX().length;i++) {
					if(i < df.getX().length-1) {
						X = X+df.getX()[i]+" ";
						}
					}
				}
				Statement stmt = conn.createStatement();
				if(df.getY().length == 1) {
					String sql = "INSERT INTO FuncDep VALUES('"+rel+"','"+X+"','"+df.getY()[0]+"')";
					stmt.executeUpdate(sql);
				}
				else {
					System.out.println("Cette dépendance n'entre pas dans FuncDep");
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		else {
			System.out.println("Ce n'est pas une dépendance fonctionnelle valide pour FuncDep");
		}
	}
	
	/**
	 * Supprime une dépendance fonctionnelle de la table FuncDep.
	 * @param df la dépendance fonctionnelle à supprimer
	 * @param rel le nom de la table concernée
	 */
	public void remove(Df df, String rel) {
		String X = "DELETE FROM FuncDep WHERE (table_name = ";
		X = X+rel+" AND lhs = ";
		for(String i:df.getX()) {
			if(i.equals(df.getX()[df.getX().length - 1]) == false) {
				X = X+i+" ";
			}
			else {
				X = X+i;
			}
		}
		X = X+" AND rhs = ";
		for(String i:df.getY()) {
			if(i.equals(df.getY()[df.getX().length - 1]) == false) {
				X = X+i+" ";
			}
			else {
				X = X+i;
			}
		}
		X = X+")";
		Statement stmt;
		try {
			stmt = conn.createStatement();
			stmt.executeUpdate(X);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	/**
	 * Ajoute une table (BdRelation) dans la base de données avec tous ses tuples.
	 * Si la table existe déjà, elle n'est pas recréée.
	 * @param bd l'objet BdRelation à ajouter dans la base de données
	 * @return true si l'ajout a réussi, false en cas d'erreur
	 */
	public boolean add(BdRelation bd){
		boolean bool = true;
		String sql = "CREATE TABLE IF NOT EXISTS "+bd.getname()+"(\n";
		String str = "";
		for(int i = 0;i < bd.getnames().size();i++){
			if(i != bd.getnames().size()-1) {
				str = str + bd.getnames().get(i) + " TEXT NOT NULL,\n";
			}
			else{
				str = str+ bd.getnames().get(i) + " TEXT NOT NULL\n";
			}
		}

		str = str + ");" ;
		sql = sql + str;
		try{
			Statement stmt = conn.createStatement();
			Statement stmt2 = conn.createStatement();
			stmt.execute(sql);
			String insert = "";
			String ji = "INSERT INTO "+bd.getname()+" VALUES('";
			for(int j = 0;j < bd.getvalue().size();j++) {
				ArrayList<String> tuple = bd.getvalue().get(j);
				insert = insert +ji;
				for(int i=0 ;i < tuple.size();i++){
					if(i != tuple.size()-1) {
						insert = insert + tuple.get(i)+"','";
					}
					else{
						insert = insert +tuple.get(i)+"');";
					}
				}
				stmt2.execute(insert);
				insert = "";
			}
		}catch(SQLException e){
			bool = false;
			e.printStackTrace();
		}
		return bool;
	}
}