<!DOCTYPE html>
<html lang="en">
    <body>
        <span id="isFailed">${isFailed}</span>
        <span id="hasErrors">${hasErrors}</span>
        <span id="ageGetErrorsEmpty">${ageGetErrorsEmpty}</span>
        <span id="ageHasErrors">${ageHasErrors}</span>
        <span id="nameGetErrorsEmpty">${nameGetErrorsEmpty}</span>
        <span id="nameHasErrors">${nameHasErrors}</span>
        <span id="unknownHasErrors">${unknownHasErrors}</span>
        <span id="getErrorsNull">${getErrorsNull}</span>
        <span id="hasErrorsNull">${hasErrorsNull}</span>
        <span id="viewAgeHasErrors">${bindingResult.hasErrors('age')}</span>
        <span id="viewNameHasErrors">${bindingResult.hasErrors('name')}</span>
    </body>
</html>
