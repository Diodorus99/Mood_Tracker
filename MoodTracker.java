import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.io.File;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner ;

public class MoodTracker {
    private static ArrayList<Mood> moods ;
    private static Scanner scnr ; 
    public MoodTracker() {
        this.moods = new ArrayList<>() ;
        this.scnr = new Scanner(System.in) ;
    }
    public static void main(String[] args) {
        MoodTracker moodTracker = new MoodTracker() ;
        System.out.println("Welcome to Mood Tracker") ;
        boolean exit = false ;
        while (!exit) {
            System.out.println("\nType 1 to add mood\n2 to delete moods (by date or specific mood)"+
            "\n3 to edit mood\n4 to search moods (by date or specific mood)"+"\n5 to show all moods"+
            "\n6 to write all moods to a file\nexit to leave") ;
            String inputChoice = scnr.nextLine() ;
            if ( inputChoice.equalsIgnoreCase("exit") ) {
                System.out.println("Leaving Mood Tracker") ;
                exit = true ;
                break;
            }
            switch (inputChoice) {
                //add mood
                case "1" :
                    addMood() ;
                    break ;
                //delete mood
                case "2" :
                    deleteMood() ;
                    break ;
                //edit mood
                case "3" :
                    editMood() ;
                    break ;
                //search mood    
                case "4" :
                    searchMood() ;
                    break ;
                //get al moods     
                case "5" :
                    displayAllMoods() ;
                    break ;
                //write mood to file    
                case "6" :
                    writeMoodToFile() ;
                    break ;
                default :
                    System.out.println("Inavlid input. Please try again") ;
                    break ;
            }
        }
        scnr.close() ;
    }
    // addMood()
    private static void addMood() {
        try {
            // ask for attributes    
            System.out.print("What is the name of the mood?") ;
            String inputName = scnr.nextLine() ;
            System.out.print("What is the date? (format; dd-MM-yyyy , press enter for default)") ;
            String inputDateStr = scnr.nextLine() ;       
            LocalDate inputDate = LocalDate.now();
            if(inputDateStr.length() != 0) {
                DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy" ) ;
                inputDate = LocalDate.parse( inputDateStr , dateFormat ) ;
            }
            System.out.print("What is the time? (format: HH:mm , press enter for default)") ;
            String inputTimeStr = scnr.nextLine() ;
            LocalTime inputTime = LocalTime.MIDNIGHT ;
            if (inputTimeStr.length() != 0 ) {
                DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm") ;
                inputTime = LocalTime.parse( inputTimeStr , timeFormat ) ;
            }
           System.out.print("Add notes (optional)") ;
            String inputNotes = scnr.nextLine() ;
            // define mood to add
            Mood newMood = new Mood() ;
            if ( inputDateStr.length() != 0 && inputTimeStr.length() != 0 && inputNotes.length() != 0 ) {
                newMood = new Mood( inputName, inputDate , inputTime , inputNotes ) ;
            } 
            if (inputDateStr.length() != 0 && inputTimeStr.length() != 0 && inputNotes.length() == 0) {
                newMood = new Mood( inputName , inputDate , inputTime ) ;
            }
            if (inputDateStr.length() != 0 && inputTimeStr.length() == 0 && inputNotes.length() != 0) {
                newMood = new Mood( inputName , inputDate , inputNotes ) ;
            }
            if (inputDateStr.length() != 0 && inputTimeStr.length() == 0 && inputNotes.length() == 0) {
                newMood = new Mood( inputName , inputDate ) ;
            }
            if (inputDateStr.length() == 0 && inputTimeStr.length() == 0 && inputNotes.length() != 0) {
                newMood = new Mood( inputName , inputNotes ) ;
            }
            if (inputDateStr.length() == 0 && inputTimeStr.length() == 0 && inputNotes.length() == 0) {
                newMood = new Mood( inputName ) ;
            }
            // Validate and add newMood
            boolean validity = isValid(newMood , moods) ;
            if (validity) {
                moods.add(newMood) ; 
                System.out.println("Mood added successfully") ;
            }
        } catch (InvalidMoodException ime) {
            System.out.println("The mood is not valid. Mood already added at date and time provided") ;
        } catch (DateTimeParseException dfe) {
            System.out.println("Incorrect format for date/time. Mood cannot be added\ndfe") ;
        } catch (Exception e) {
            System.out.println("Invalid input") ;
        }
    }
    //Validate Mood
    private static boolean isValid( Mood specificMood , ArrayList<Mood> moodArrayList ) throws InvalidMoodException {
        if ( !moodArrayList.isEmpty() ) {
            for ( Mood mood : moodArrayList ) {
                if (mood.getDate().equals(specificMood.getDate()) && mood.getTime().equals(specificMood.getTime()) ) {
                    throw new InvalidMoodException() ;
                }
            }
        }
        return true ;
    }
    // deleteMood()
    private static void deleteMood() {
        System.out.print("Do you wsih to delete moods by date (type 1) or delete a specific mood (type 2)?") ;
        String deleteOption = scnr.nextLine() ;
        while (!deleteOption.equals("1") && !deleteOption.equals("2") ) {
            System.out.println("Invalid input") ; 
            deleteOption = scnr.nextLine() ;
        }
        if (deleteOption.equals("1") ) {
            deleteByDate() ; 
        } else if (deleteOption.equals("2")) {
            deleteSpecificMood() ;
        } 
    }
    //by date
    private static void deleteByDate() {
        try {
            System.out.print("Provide date to delete moods (format: dd/MM/yyyy)") ;
            String inputDateStr = scnr.nextLine() ;
            DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy" ) ;
            LocalDate inputDate = LocalDate.parse( inputDateStr , dateFormat ) ;   
            int moodsDeleted = 0 ;
            if ( !moods.isEmpty() ) {
                for ( Mood mood : moods ) {
                    if (mood.getDate().equals(inputDate)) {
                        moods.remove(mood) ;
                        System.out.println("Mood "+mood.getName()+" at "+mood.getTime()+" successfully deleted") ;
                        moodsDeleted += 1 ;
                    }
                }
                if (moodsDeleted == 0 ) {
                    System.out.println("No moods found at date "+inputDate+" to deleted") ;
                }
            } else { System.out.println("No moods available to delete") ; }
        } catch (DateTimeParseException dfe) {
            System.out.println("Incorrect format for date/time. Mood cannot be found\ndfe") ;
        } catch (Exception e) {
            System.out.println("Error occured: "+e.getMessage()) ;
        }
    }
    // delete specific Mood
    private static void deleteSpecificMood() {
        try {
            System.out.print("Provide name of mood to delete") ;
            String inputName = scnr.nextLine() ;
            System.out.print("Provide date of mood to delete (format: dd/MM/yyyy)") ;
            String inputDateStr = scnr.nextLine() ;
            DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy" ) ;
            LocalDate inputDate = LocalDate.parse( inputDateStr , dateFormat ) ;   
            System.out.print("Provide time of mood to delete (format: HH:mm)") ;
            String inputTimeStr = scnr.nextLine() ;
            DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm" ) ;
            LocalTime inputTime = LocalTime.parse( inputTimeStr , timeFormat ) ;
            Mood moodToDelete = new Mood(inputName , inputDate , inputTime) ;
            int moodsDeleted = 0 ;
            if ( !moods.isEmpty() ) {
                for ( Mood mood : moods ) {
                    if (mood.equals(moodToDelete)) {
                        moods.remove(mood) ;
                        System.out.println("Mood successfully deleted") ;
                        moodsDeleted += 1 ;
                    }
                }
                if (moodsDeleted == 0) {
                    System.out.println("No moods found to delete") ;
                }
            } else { System.out.println("No moods available to delete") ; }
        } catch (DateTimeParseException dfe) {
            System.out.println("Incorrect format for date/time.\ndfe") ;
        } catch (Exception e) {
            System.out.println("Error occured: "+e.getMessage()) ;
        }
    }
    // editMood()
    private static void editMood() {
        try {
            System.out.print("Provide name of mood to edit") ;
            String inputName = scnr.nextLine() ;
            System.out.print("Provide date of mood to edit (format: dd/MM/yyyy)") ;
            String inputDateStr = scnr.nextLine() ;
            DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy" ) ;
            LocalDate inputDate = LocalDate.parse( inputDateStr , dateFormat ) ;   
            System.out.print("Provide time of mood to edit (format: HH:mm)") ;
            String inputTimeStr = scnr.nextLine() ;
            DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm" ) ;
            LocalTime inputTime = LocalTime.parse( inputTimeStr , timeFormat ) ;
            Mood moodToEdit = new Mood(inputName , inputDate , inputTime) ;
            int moodsFound = 0 ;
            if ( !moods.isEmpty() ) {
                for ( Mood mood : moods ) {
                    if (mood.equals(moodToEdit)) {
                        System.out.print("Add notes to mood") ;
                        String inputNotes = scnr.nextLine() ;
                        mood.setNotes(inputNotes) ;
                        System.out.println("Note added successfully") ;
                        moodsFound += 1 ;
                    }
                }
                if (moodsFound == 0) {
                    System.out.println("Mood to edit was not found") ;
                }
            } else { System.out.println("No moods available to edit") ; }
        } catch (DateTimeParseException dfe) {
            System.out.println("Incorrect format for date/time\ndfe") ;
        } catch (Exception e) {
            System.out.println("Error occured: "+e.getMessage()) ;
        } 
    } 
    // searchMood()
    private static void searchMood() {
        System.out.print("Do you wish to display moods for specific date (type 1) or to display a specific mood (type 2)") ;
        String searchOption = scnr.nextLine() ;
        while (!searchOption.equals("1") && !searchOption.equals("2") ) {
            System.out.println("Invalid input") ; 
            searchOption = scnr.nextLine() ;
        }
        if (searchOption.equals("1") ) {
            searchByDate() ; 
        } else if (searchOption.equals("2")) {
            searchSpecificMood() ;
        } 
    }
    //by date
    private static void searchByDate() {
        try {
            System.out.print("Provide date to search moods (format: dd/MM/yyyy)") ;
            String inputDateStr = scnr.nextLine() ;
            DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy" ) ;
            LocalDate inputDate = LocalDate.parse( inputDateStr , dateFormat ) ;   
            int moodsFound = 0 ;
            if ( !moods.isEmpty() ) {
                for ( Mood mood : moods ) {
                    if (mood.getDate().equals(inputDate)) {
                        System.out.println(mood) ;
                        moodsFound += 1 ;
                    }
                }
                if (moodsFound == 0 ) {
                    System.out.println("No moods found at date "+inputDate+" to display") ;
                }
            } else { System.out.println("No moods available to display") ; }
        } catch (DateTimeParseException dfe) {
            System.out.println("Incorrect format for date/time.\ndfe") ;
        } catch (Exception e) {
            System.out.println("Error occured: "+e.getMessage()) ;
        }
    }
    // search specific Mood
    private static void searchSpecificMood() {
        try {
            System.out.print("Provide name of mood to search") ;
            String inputName = scnr.nextLine() ;
            System.out.print("Provide date of mood to search (format: dd/MM/yyyy)") ;
            String inputDateStr = scnr.nextLine() ;
            DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy" ) ;
            LocalDate inputDate = LocalDate.parse( inputDateStr , dateFormat ) ;   
            System.out.print("Provide time of mood to search (format: HH:mm)") ;
            String inputTimeStr = scnr.nextLine() ;
            DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm" ) ;
            LocalTime inputTime = LocalTime.parse( inputTimeStr , timeFormat ) ;
            Mood moodToSearch = new Mood(inputName , inputDate , inputTime) ;
            int moodsFound = 0 ;
            if ( !moods.isEmpty() ) {
                for ( Mood mood : moods ) {
                    if (mood.equals(moodToSearch)) {
                        System.out.println(mood) ;
                        moodsFound += 1 ;
                    }
                }
                if (moodsFound == 0) {
                    System.out.println("No moods found to display") ;
                }
            } else { System.out.println("No moods available to display") ; }
        } catch (DateTimeParseException dfe) {
            System.out.println("Incorrect format for date/time.\ndfe") ;
        } catch (Exception e) {
            System.out.println("Error occured: "+e.getMessage()) ;
        }
    }
    // displayAllMoods()
    private static void displayAllMoods() {
        if ( !moods.isEmpty() ) {
            for ( Mood mood : moods ) {
                System.out.println(mood) ;
            }
        } else { System.out.println("No moods available to display") ; }    
    }
    // writeMoodToFile()
    private static void writeMoodToFile() {
        try {
            File myMoodFile = new File("moods.txt") ;
            FileWriter writer = new FileWriter("moods.txt") ;
            BufferedWriter buffWriter = new BufferedWriter(writer) ;
            buffWriter.write("Moods") ;
            if ( !moods.isEmpty() ) {
                for ( Mood mood : moods ) {
                    buffWriter.write(mood.toString()) ;
                    buffWriter.newLine() ;
                }
            } else { buffWriter.write("No moods available") ; }    
        } catch (IOException e) {
            System.out.println("an error occured: "+e.getMessage()) ;
        } finally {
            buffWriter,close() ;
        }
    }

}
