package com.trainticketing.app.controller;

import com.trainticketing.app.domain.Station;
import com.trainticketing.app.domain.User;
import com.trainticketing.app.domain.UserType;
import com.trainticketing.app.dto.RouteResponseDTO;
import com.trainticketing.app.repository.StationRepository;
import com.trainticketing.app.repository.UserRepository;
import com.trainticketing.app.service.BookingService;
import com.trainticketing.app.service.SearchService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Controller
public class WebController
{
    private final PasswordEncoder passwordEncoder;
    private StationRepository stationRepository;
    private UserRepository userRepository;
    private SearchService searchService;
    private BookingService bookingService;
    public WebController(StationRepository stationRepository, SearchService searchService, UserRepository userRepository, PasswordEncoder passwordEncoder, BookingService bookingService)
    {
        this.stationRepository = stationRepository;
        this.searchService = searchService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.bookingService = bookingService;
    }
    @GetMapping("/")
    public String showHomePage(Model model)
    {
        List<Station> stations = stationRepository.findAll();
        model.addAttribute("stations", stations);
        return "index";
    }
    @GetMapping("/search")
    public String search(@RequestParam Long departureStationId, @RequestParam Long arrivalStationId, Model model)
    {
        try
        {
            List<RouteResponseDTO> routes = searchService.search(departureStationId, arrivalStationId);
            model.addAttribute("routes", routes);
            return "results";
        }
        catch (RuntimeException e)
        {
            model.addAttribute("errorMessage",e.getMessage());
            model.addAttribute("stations", stationRepository.findAll());
            return "index";
        }
    }
    @GetMapping("/checkout")
    public String showCheckoutPage()
    {
        return "checkout";
    }
    @PostMapping("/book")
    public String processBooking(@RequestParam List<Long> trainIds,
                                 @RequestParam List<Long> routeIds,
                                 @RequestParam List<Long> fromStationIds,
                                 @RequestParam List<Long> toStationIds,
                                 @RequestParam int numberOfTickets,
                                 @RequestParam(required=false) String guestName,
                                 @RequestParam(required=false) String guestEmail,
                                 Principal principal,
                                 Model model,
                                 RedirectAttributes redirectAttributes)
    {
        try
        {
            User bookingUser;
            if (principal != null)
            {
                bookingUser = userRepository.findByEmail(principal.getName()).orElseThrow(() -> new RuntimeException("Session error"));
            }
            else
            {
                Optional<User> existingUser = userRepository.findByEmail(guestEmail);
                if (existingUser.isPresent())
                {
                    bookingUser = existingUser.get();
                }
                else
                {
                    bookingUser = new User();
                    bookingUser.setName(guestName);
                    bookingUser.setEmail(guestEmail);
                    bookingUser.setUserType(UserType.GUEST);
                    bookingUser.setPassword(passwordEncoder.encode("GUEST_NO_LOGIN"));
                    bookingUser = userRepository.save(bookingUser);
                }
            }
            for (int i=0;i<trainIds.size();i++)
            {
                bookingService.addBooking(bookingUser.getId(),trainIds.get(i),routeIds.get(i),fromStationIds.get(i),toStationIds.get(i),numberOfTickets);
            }
            model.addAttribute("message", "Booking successful! Check your email for confirmation.");
            return "success";
        }
        catch (RuntimeException e)
        {
            redirectAttributes.addFlashAttribute("errorMessage", "A problem has occured while booking: " + e.getMessage());
            return "redirect:/";
        }
    }
}
