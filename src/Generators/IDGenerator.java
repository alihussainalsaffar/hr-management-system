package Generators;

import java.io.Serializable;

public class IDGenerator implements Serializable {

    private static final long serialVersionUID = 1L;
    private int lastEmployeeId = 1000;
    private int lastDepId = 500;

    /**
     * Name: generateEmployeeId
     *
     * @author Faisal Alasfoor Purpose: Generates a unique employee ID by
     * incrementing the internal counter.
     *
     * Input: None Output: None Effect: Returns the next available employee ID
     * and updates the counter.
     *
     * @param none
     * @return void
     */
    public int generateEmployeeId() {
        return lastEmployeeId++;
    }

    /**
     * Name: generateDepartmentID
     *
     * @author Faisal Alasfoor Purpose: Generates a unique department ID by
     * incrementing the internal counter.
     *
     * Input: None Output: None Effect: Returns the next available department ID
     * and updates the counter.
     *
     * @param none
     * @return void
     */
    public int generateDepartmentID() {
        return lastDepId++;
    }

    /**
     * Name: setLastDepId
     *
     * @author Faisal Alasfoor Purpose: Sets the last used department ID to the
     * provided value.
     *
     * Input: An integer representing the last department ID to store. Output:
     * None Effect: Updates the department ID counter used for generating new
     * IDs.
     *
     * @param none
     * @return void
     */
    public void setLastDepId(int lastDepId) {
        this.lastDepId = lastDepId;
    }

    /**
     * Name: getLastDepId
     *
     * @author Faisal Alasfoor Purpose: Returns the last used department ID from
     * the internal state.
     *
     * Input: None Output: An integer representing the last department ID.
     * Effect: Provides access to the current counter without changing it.
     *
     * @param none
     * @return void
     */
    public int getLastDepId() {
        return lastDepId;
    }
}
