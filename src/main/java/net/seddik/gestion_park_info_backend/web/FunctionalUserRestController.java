package net.seddik.gestion_park_info_backend.web;

import lombok.AllArgsConstructor;
import net.seddik.gestion_park_info_backend.Service.FunctionalUserService;
import net.seddik.gestion_park_info_backend.dtos.FunctionalUserDTO;
import net.seddik.gestion_park_info_backend.dtos.FunctionalUserSearchDTO;
import net.seddik.gestion_park_info_backend.enums.Function;
import net.seddik.gestion_park_info_backend.exception.DivisionNotFoundException;
import net.seddik.gestion_park_info_backend.exception.FunctionalUserNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@PreAuthorize("hasAuthority('SCOPE_ADMIN')")
public class FunctionalUserRestController {
    private FunctionalUserService functionalUserService;

    @GetMapping("/pageFunctionalUsers")
    public Page<FunctionalUserDTO> functionalUsers(@RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "10") int size){
        return functionalUserService.ListFunctionalUsers(PageRequest.of(page, size));
    }
    @PreAuthorize("hasAnyAuthority('SCOPE_Responsable_Division','SCOPE_ADMIN')")
    @GetMapping("/functionalUsers/{id}")
    public FunctionalUserDTO functionalUser(@PathVariable(name="id") Long id) throws FunctionalUserNotFoundException {
        return functionalUserService.functionalUser(id);
    }
    @PostMapping("/functionalUser")
    public FunctionalUserDTO saveFunctionalUser(@RequestBody FunctionalUserDTO request) throws DivisionNotFoundException {
        return functionalUserService.save(request);
    }
    @PutMapping("/functionalUsers/{id}")
    public FunctionalUserDTO updateFunctionalUser(@PathVariable Long id, @RequestBody FunctionalUserDTO functionalUserDTO) throws DivisionNotFoundException {
        return functionalUserService.update(id,functionalUserDTO);
    }
    @DeleteMapping("/functionalUsers/{id}")
    public void deleteFunctionalUser(@PathVariable Long id){
        functionalUserService.deleteById(id);
    }
    @GetMapping("/functionalUsers/{function}/function")
    public List<FunctionalUserDTO> getFunctionalUsersByFunction(@PathVariable Function function){
        return functionalUserService.getUsersByRole(function);
    }
    @PreAuthorize("hasAnyAuthority('SCOPE_ADMIN','SCOPE_Responsable_Division','SCOPE_Administrateur_Stock')")
    @GetMapping("/functionalUsers/function")
    public List<String> getFunctionalUsersFunctions()
    {
        return functionalUserService.getAllFunctions();
    }
    @PreAuthorize("hasAnyAuthority('SCOPE_ADMIN','SCOPE_Responsable_Division','SCOPE_Administrateur_Stock','SCOPE_Administrateur_Réseau')")
    @GetMapping("/functionalUsers/divisionsName")
    public List<String> getFunctionalUsersDivisions()
    {
        return functionalUserService.getAllDivisionNames();
    }
    @PreAuthorize("hasAnyAuthority('SCOPE_ADMIN','SCOPE_Responsable_Division','SCOPE_Administrateur_Réseau','SCOPE_Administrateur_Stock')")
    @GetMapping("/functionalUsers/{divisionName}/specificDivision")
    public List<FunctionalUserDTO> getFunctionalUsersByDivision(@PathVariable String divisionName)
    {
        return functionalUserService.getUsersByDivision(divisionName);
    }
    @PreAuthorize("hasAnyAuthority('SCOPE_Responsable_Division','SCOPE_Utilisateur_Simple','SCOPE_ADMIN','SCOPE_Administrateur_Stock','SCOPE_Administrateur_Réseau')")
    @GetMapping("/functionalUsers/byEmail")
    public FunctionalUserDTO getFunctionalUserByEmail(@RequestParam String email)
    {
        return functionalUserService.getUserByEmail(email);
    }
    @PostMapping("/functionalUsers/search")
    public Page<FunctionalUserDTO> searchFunctionalUsers(@RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "10") int size,
                                                         @RequestBody FunctionalUserSearchDTO functionalUserSearchDTO)
    {
        return functionalUserService.searchFunctionalUsers(functionalUserSearchDTO,PageRequest.of(page,size));
    }

}
