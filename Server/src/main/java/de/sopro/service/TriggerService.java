package de.sopro.service;

import de.sopro.model.Trigger;
import de.sopro.model.Attribute;
import de.sopro.model.Conditiontype; // Enum
// import de.sopro.repository.TriggerRepository;
import de.sopro.repository.TriggerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service //
/* Trigger-Check for Form. A Trigger is set off, if a condition is met. */
@Transactional //
public class TriggerService {

  @Autowired
  private TriggerRepository triggerRepository;

  // At least one Trigger needs to be set off.
  // dataObject Map = Key is attributeName and Value
  public Boolean checkTrigger(Long formID,Map<String, Object> dataObject) {
    if (formID == null || dataObject == null) {
        return false;
    }
    //get(in list) all trigger for this form.
    List<Trigger> triggers = triggerRepository.findByAttribute_Form_FormId(formID);

  //go through every Trigger and check if they are set off
  for (Trigger trigger: triggers){
    if (isTriggerActive(trigger, dataObject)){
      return true; //if at least one trigger is set off, return true
    }
  }
  return false; //no trigger was set off
}

  // checks if just one trigger is set off???
  private Boolean isTriggerActive(Trigger trigger, Map<String, Object> dataObject) {
    // get the attribute for this trigger
    Attribute attribute = trigger.getAttribute();
    String attributeName = attribute.getName();

    if (!dataObject.containsKey(attributeName)) {
      return false; // no attribute was found
    }

    // get value from the left side of the condition
    Object leftValue = dataObject.get(attributeName);
    // get the comparison value from the trigger/right side of the condition
    String rightValue = trigger.getRightCondition();

    // if value is Null, nothing to compare
    if (leftValue == null) {
      return false;
    }
    try {
      // compare
      return compare(leftValue.toString(), rightValue, trigger.getConditiontype());
    } catch (Exception e) {
      return false; // if there is an error, return false
    }
  }

  // compare two values based on the conditiontypes
  private Boolean compare(String left, String right, Conditiontype type) {
    switch (type) {
      case EQUAL:

        return left.equals(right);
      case NOTEQUAL:

        return !left.equals(right);
      case GREATER:
        // left value is bigger ( 60 > 50)
        return parseNumber(left) > parseNumber(right);
      case SMALLER:
        // left value is smaller ( 30 < 50)
        return parseNumber(left) < parseNumber(right);
      //case GREATER_EQUALS:
        // left value is equal or bigger ( 50 >= 50)
      //  return parseNumber(left) >= parseNumber(right);
      //case LESS_EQUALS:
        // left value is equal or smaller (. 50 <= 50)
      //  return parseNumber(left) <= parseNumber(right);
      default:
        return false;
    }
  }

  // change string to number
  private double parseNumber(String value) {
    try {
      return Double.parseDouble(value);
    } catch (NumberFormatException e) {
      return 0; // if it is not a number
    }
  }
}