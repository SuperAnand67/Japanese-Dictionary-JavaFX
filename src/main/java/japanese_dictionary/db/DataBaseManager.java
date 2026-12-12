package japanese_dictionary.db;

import japanese_dictionary.model.KanjiList;
import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 *
 * @author superanand67
 */
public class DataBaseManager {
    
    // For all Operating Systems
    private String Homeuser = System.getProperty("user.home");
    private String url;
    private File appFolder = new File(Homeuser,".japanesedictionary");
    private File dbFile = new File(appFolder,"kanjiDict.db"); 
    
    // For linux only use
    //String url = "jdbc:sqlite:/opt/japanesedictionary/lib/app/kanjiDict.db";
    
    // for local and testing use
    //String urlT = "jdbc:sqlite:kanjiDict.db";
    private Connection con;

    public DataBaseManager() {
        
        try {
           
           if (!appFolder.exists()) {
            appFolder.mkdirs();
            } 
            
           if (!dbFile.exists()) {
                System.out.println("Installing Database .....");
            
               try (InputStream in = getClass().getResourceAsStream("/japanese_dictionary/kanjiDict.db")) {
                   Files.copy(in, dbFile.toPath(),StandardCopyOption.REPLACE_EXISTING);
               }
            } 
           
           url = "jdbc:sqlite:" + dbFile.getAbsolutePath();
           
           con = DriverManager.getConnection(url);
            System.out.println("Successfully Connected to Database !!!!");
        }
        catch (IOException | SQLException e) {
            System.out.println("Error Connecting DataBase !!!");
            e.printStackTrace();
        } 
    }
    
    public List<KanjiList> searchDB(String searchTerm){
        //KanjiList res = null;
        
        List<KanjiList> resultList = new ArrayList<>();
        
        String sqlQuery = "SELECT * FROM kanji_list WHERE kanji = ? OR meaning LIKE ? OR strokes = ?;";
        
        try(PreparedStatement pst = con.prepareStatement(sqlQuery);) {
      
            pst.setString(1, searchTerm);
            pst.setString(2, "%" + searchTerm + "%");
            pst.setString(3,searchTerm);

            ResultSet rs1 = pst.executeQuery();
                        
            while(rs1.next()) {
                 //String k1 = rs1.getString("kanji");
                 //String m1 = rs1.getString("meaning");
                 
                 KanjiList wordlist;
                 wordlist = new KanjiList(rs1.getString("kanji"),
                                          rs1.getString("onyomi"),
                                         rs1.getString("kunyomi"),
                                         rs1.getString("meaning"),
                                         rs1.getInt("strokes"));
                 
                 resultList.add(wordlist);
                 
                }                 
            }
        catch (SQLException e) {
                    System.out.println("Error Connecting DataBase !!!");
                    e.printStackTrace();
         }

         return resultList;
    }
        
    public KanjiList getKanji(String kanjiS){
        
        KanjiList resultWord = null;
        
        String SqlQuery2 = "SELECT * FROM kanji_list WHERE kanji = ?;";
                                
         try(PreparedStatement pst2 = con.prepareStatement(SqlQuery2);) {
             
            pst2.setString(1, kanjiS);

            ResultSet rs = pst2.executeQuery();
            
            if(rs.next()) {
                resultWord = new KanjiList(rs.getString("kanji"),
                                              rs.getString("onyomi"),
                                             rs.getString("kunyomi"),
                                             rs.getString("meaning"),
                                             rs.getInt("strokes"));
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
         
        return resultWord;
    }

    public void bookmarked(int isBookmarked,String kanji){
        String sqlQuery3 = "UPDATE kanji_list SET is_bookmarked = ? WHERE kanji = ?;";
        
        try(PreparedStatement pst3 = con.prepareStatement(sqlQuery3);) {

            pst3.setString(1, String.valueOf(isBookmarked));
            pst3.setString(2, kanji);
            
            pst3.executeUpdate();
            
        }
        catch (SQLException e) {
            System.out.println("Error Updating DB !!! ");
            e.printStackTrace();
        }
        
        }
    
    public List<KanjiList> bookmarks() {
        
        List<KanjiList> bookmarkList = new ArrayList<>();
        
        String sqlQuery4 = "SELECT * FROM kanji_list WHERE is_bookmarked = 1;";
        
        try(PreparedStatement pst4 = con.prepareStatement(sqlQuery4);) {
            
            ResultSet bookMarks = pst4.executeQuery();
            
            while(bookMarks.next()) {
                KanjiList BookMarked;
                
                BookMarked = new KanjiList(bookMarks.getString("kanji"),
                                               bookMarks.getString("onyomi"),
                                              bookMarks.getString("kunyomi"),
                                              bookMarks.getString("meaning"),
                                              bookMarks.getInt("strokes"));
                               
                bookmarkList.add(BookMarked);
            }
            
        }
        catch (SQLException e) {
            System.out.println("Error While Getting Bookmarks !!! ");
            e.printStackTrace();
        }
        
        return bookmarkList;
    }
    
    public boolean bookmarkBtn(String kanji) {
        
        String sqlQuery5 = "SELECT * FROM kanji_list WHERE kanji = ?;";
        
        try(PreparedStatement pst5 = con.prepareStatement(sqlQuery5);) {
            
            pst5.setString(1, kanji);
            
            ResultSet Btn = pst5.executeQuery();
            
            return Btn.getInt("is_bookmarked") == 1;
        }
        catch (SQLException e) {
            e.printStackTrace();
            return false;
            
        } 
    }
    
    public List<KanjiList> showAll() { 
        
        List<KanjiList> All = new ArrayList<>();
        
        String sqlQuery5 = "SELECT * FROM kanji_list;";
        
        try(PreparedStatement pst6 = con.prepareStatement(sqlQuery5);) {
            
            ResultSet kanji = pst6.executeQuery();
            
            while(kanji.next()) {
                KanjiList AllList= new KanjiList(kanji.getString("kanji"),
                                               kanji.getString("onyomi"),
                                              kanji.getString("kunyomi"),
                                              kanji.getString("meaning"),
                                              kanji.getInt("strokes"));
                
                All.add(AllList);
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
             return All;  
    }
    
    public void addKanji(String kanji,String meaning,String onyomi,String kunyomi,int strokes) {
        
        String sqlQuery6 = "INSERT INTO kanji_list(kanji,meaning,onyomi,kunyomi,strokes) VALUES (?,?,?,?,?);";
        
        try(PreparedStatement pst7 = con.prepareStatement(sqlQuery6);) {
            
            pst7.setString(1, kanji);
            pst7.setString(2, meaning);
            pst7.setString(3, onyomi);
            pst7.setString(4, kunyomi);
            pst7.setInt(5, strokes);
            
            pst7.executeUpdate();
            
            System.out.println(kanji +" Added Successfully");
        }
        catch (SQLException e) {
            System.out.println("Error Adding New Kanji !!! ");
            e.printStackTrace();
        }
    }
    
    public void deleteKanji(String kanji) {
        String sqlQuery7 = "DELETE FROM kanji_list WHERE kanji = ?;";
        
        try(PreparedStatement pst8 = con.prepareStatement(sqlQuery7);) {
            
            pst8.setString(1, kanji);
            
            pst8.executeUpdate();
            
            System.out.println(kanji +" Removed Successfully");
            
        }
        catch (SQLException ex) {
            System.out.println("Error While Deleting a Kanji !!! ");
            ex.printStackTrace();
        }
    }
    
}
