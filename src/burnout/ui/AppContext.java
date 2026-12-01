package burnout.ui;

// What the screens need from the main window. Keeping this small means
// the screens do not need to know how the window is made.
public interface AppContext {
    // Saves all data to the file. Returns false if it could not be saved.
    boolean save();

    // Updates the name shown in the sidebar after the profile is changed.
    void updateUserInfo();

    // Deletes the profile, all records and the data file, then goes back to the start page.
    void deleteProfile();

    // Saves and goes back to the start page without deleting anything.
    void showStartPage();
}
