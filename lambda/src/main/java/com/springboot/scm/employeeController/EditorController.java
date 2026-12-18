package com.springboot.scm.employeeController;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.employeeServices.EmployeeService;
import com.springboot.scm.entities.Article;
import com.springboot.scm.entities.Complain;
import com.springboot.scm.entities.ContentCategory;
import com.springboot.scm.entities.ContentSubCategory;
import com.springboot.scm.entities.Live;
import com.springboot.scm.entities.Advertisements;
import com.springboot.scm.entities.SlidingText;
import com.springboot.scm.entities.SocialMediaUrls;
import com.springboot.scm.enums.ArticleApprovalStatus;
import com.springboot.scm.forms.ArticleForm;
import com.springboot.scm.forms.LiveForm;
import com.springboot.scm.forms.OpeningForm;
import com.springboot.scm.forms.AdvertisementsForm;
import com.springboot.scm.forms.SlidingTextForm;
import com.springboot.scm.forms.SocialMediaUrlsForm;
import com.springboot.scm.forms.SubCategoryAdvertisementForm;
import com.springboot.scm.helpers.AppConstants;
import com.springboot.scm.helpers.EmployeeHelper;
import com.springboot.scm.helpers.Message;
import com.springboot.scm.helpers.MessageType;
import com.springboot.scm.helpers.ResourceNotFoundException;
import com.springboot.scm.repositories.ArticleRepository;
import com.springboot.scm.repositories.SocialMediaUrlsRepo;
import com.springboot.scm.services.ArticleService;
import com.springboot.scm.services.ComplainService;
import com.springboot.scm.services.ContentCategoryService;
import com.springboot.scm.services.ContentSubCategoryService;
import com.springboot.scm.services.ImageService;
import com.springboot.scm.services.LiveService;
import com.springboot.scm.services.AdvertisementsService;
import com.springboot.scm.services.SlidingTextService;
import com.springboot.scm.services.SocialMediaUrlsService;
import com.springboot.scm.util.SocialMediaUrlUtil;
import com.springboot.scm.validator.CreateGroup;
import com.springboot.scm.validator.UpdateGroup;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@Controller
@RequestMapping("/editor")
@RequiredArgsConstructor
public class EditorController<subCategoryService> {
	
	@Autowired
	private AdvertisementsService advertisementsService;
	
	@Autowired
	private ComplainService complainService;
	
	@Autowired
	private SocialMediaUrlsService socialMedia;
	
	@Autowired
	private ImageService cloudinaryService;
	
	@Autowired
	private SlidingTextService slidingTextService;
	
	@Autowired
	private LiveService liveService;
	
	@Autowired
	private EmployeeService employeeService;
	
	@Autowired
	private ArticleService articleService;
	
	@Autowired
	private  ContentCategoryService categoryService;
	
	@Autowired
	private ContentSubCategoryService subCategoryService;
	
	@Autowired
    private  ArticleRepository articleRepository;

	@Autowired
    private  SocialMediaUrlsRepo socialMediaUrlsRepository;
	
  @GetMapping("/dashboard")
    public String dashboard(Model model) {

        // =====================================
        // ARTICLE STATISTICS
        // =====================================

        model.addAttribute(
            "totalArticles",
            articleRepository.count()
        );

        model.addAttribute(
            "pendingArticles",
            articleRepository.countByApprovalStatus(
                ArticleApprovalStatus.PENDING
            )
        );

        model.addAttribute(
            "approvedArticles",
            articleRepository.countByApprovalStatus(
                ArticleApprovalStatus.APPROVED
            )
        );

        model.addAttribute(
            "rejectedArticles",
            articleRepository.countByApprovalStatus(
                ArticleApprovalStatus.REJECTED
            )
        );

        model.addAttribute(
            "changesRequestedArticles",
            articleRepository.countByApprovalStatus(
                ArticleApprovalStatus.CHANGES_REQUESTED
            )
        );

        model.addAttribute(
            "draftArticles",
            articleRepository.countByStatus("DRAFT")
        );

        model.addAttribute(
            "publishedArticles",
            articleRepository.countByStatus("PUBLISHED")
        );

        model.addAttribute(
            "scheduledArticles",
            articleRepository.countByStatus("SCHEDULED")
        );

        model.addAttribute(
            "archivedArticles",
            articleRepository.countByStatus("ARCHIVED")
        );

        model.addAttribute(
            "totalArticleViews",
            articleRepository.getTotalNewsViews()
        );

        // =====================================
        // SOCIAL MEDIA STATISTICS
        // =====================================

        model.addAttribute(
            "totalSocialPosts",
            socialMediaUrlsRepository.count()
        );

        LocalDate today = LocalDate.now();

        LocalDateTime startOfDay = today.atStartOfDay();

        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        model.addAttribute(
            "todaySocialPosts",
            socialMediaUrlsRepository.countByDateTimeBetween(
                startOfDay,
                endOfDay
            )
        );

        model.addAttribute(
            "recentSocialPosts",
            socialMediaUrlsRepository
                .findTop5ByOrderByDateTimeDesc()
        );


model.addAttribute("sortYoutubePosts",
    socialMediaUrlsRepository.countByYoutubeSortLinkIsNotNullAndYoutubeSortLinkNot(""));

model.addAttribute("youtubePosts",
		socialMediaUrlsRepository
		.countByYoutubeLinkIsNotNullAndYoutubeLinkNot(""));

model.addAttribute("instagramPosts",
    socialMediaUrlsRepository
        .countByInstagramSortLinkIsNotNullAndInstagramSortLinkNot(""));

model.addAttribute("facebookPosts",
    socialMediaUrlsRepository
        .countByFacebookSortLinkIsNotNullAndFacebookSortLinkNot(""));

model.addAttribute("emergencyVideos",
    socialMediaUrlsRepository
        .countByEmergencyVideoIsNotNullAndEmergencyVideoNot(""));

model.addAttribute("otherPosts",
		socialMediaUrlsRepository.countByOtherLinkIsNotNullAndOtherLinkNot(""));

        
        // =====================================
        // DASHBOARD PAGE
        // =====================================

        return "editor/dashboard";
    }	
	@RequestMapping("/advertisement/add")
	public String advertisementsSave(Model model) {
		
		AdvertisementsForm advertisementsForm=new AdvertisementsForm();
		model.addAttribute("advertisementsForm",advertisementsForm);
	
	return "editor/add_advertisement";
	}
	
	@RequestMapping(value="/advertisement/save",method=RequestMethod.POST)
	public String processAdvertisements(@Validated(CreateGroup.class)
									@ModelAttribute AdvertisementsForm advertisementsForm,
							        BindingResult bindingResult,
							        HttpSession session,
							        Model model) {
		
		if(bindingResult.hasErrors()) {
			
			session.setAttribute("message", Message.builder()
	.content("Correct folowing errors")
			.type(MessageType.red)
			.build());
	return "editor/add_advertisement";
	}
	
	Advertisements advertise=new Advertisements();
	
	String filename=UUID.randomUUID().toString();
	
	
	try {
	String fileUrl=cloudinaryService.uploadFile(advertisementsForm.getFile(), filename);
	
	advertise.setSignInDate(LocalDate.now());
	advertise.setAdvertisementsType(advertisementsForm.getAdvertisementsType());
	advertise.setAbout(advertisementsForm.getAbout());
	advertise.setMediaUrl(fileUrl);
	advertise.setCloudinaryId(filename);
	
	String contentType=advertisementsForm.getFile().getContentType();
	if(contentType.startsWith("video")) {
	advertise.setMediaType("VIDEO");
	}else {
		advertise.setMediaType("IMAGE");
	}    
	
	
	advertisementsService.saveAdvertisements(advertise);
	
	Message message=Message.builder()
			.content("Slide submited successfully")
			.type(MessageType.green)
			.build();
	
	session.setAttribute("message",message);
	
	return "redirect:/editor/advertisement/viewAdvertisement";	
	}
	
	catch(ResourceNotFoundException e) {
		
		model.addAttribute("error",e.getMessage());
	model.addAttribute("advertisementsForm",advertisementsForm);
	
	return "editor/add_advertisement";
			
		}
	
		
	}
	
	//Main slide
	@RequestMapping("/advertisement/viewAdvertisement")
	public String viewAdvertisementsTable(Model model) {
		List<Advertisements> advertisements=advertisementsService.getAllAdvertisements();
		model.addAttribute("advertisements",advertisements);
	
	return "editor/view_advertisement";
	}
	
	
	@RequestMapping("/advertisement/update/{advertisementId}")
	public String updateAdvertisement(@PathVariable String advertisementId,
									Model model) {
		AdvertisementsForm advertisementsForm =new AdvertisementsForm();
     Advertisements advertise= advertisementsService.getByAdvertisementId(advertisementId).orElseThrow(()-> new RuntimeException("Not Found"));
	
     advertisementsForm.setAdvertisementsType(advertise.getAdvertisementsType());
     advertisementsForm.setAbout(advertise.getAbout());
     advertisementsForm.setMediaUrl(advertise.getMediaUrl());
	 model.addAttribute("advertisementsForm",advertisementsForm);
	 model.addAttribute("advertisementId",advertisementId);
	
	 return "editor/update_advertisement";
	}
	
	@RequestMapping ("/advertisement/do-update/{advertisementId}")
	public String updateAdvertisement(@Validated(UpdateGroup.class)
								  @ModelAttribute AdvertisementsForm advertisementsForm,
								  @PathVariable String advertisementId,
								  BindingResult bindingResult,
			                      HttpSession session,Model model) {
	if(bindingResult.hasErrors()) {
			
			session.setAttribute("message", Message.builder()
	.content("Correct folowing errors")
			.type(MessageType.red)
			.build());
	return "editor/update_advertisement";
	}
	
			Advertisements advertise= advertisementsService.getByAdvertisementId(advertisementId).orElseThrow(()-> new RuntimeException("Not Found"));
	
	
	try {
	        	
	       if(advertisementsForm.getFile()!=null && !advertisementsForm.getFile().isEmpty()) {
	    	   
	    	 //delete old cloudinary file
	String type=advertise.getMediaType();
	String cloudinaryId=advertise.getCloudinaryId();
	
	
	cloudinaryService.deleteCloudinaryFile(cloudinaryId, type);
	
	//set new cloudinary file
	String filename=UUID.randomUUID().toString();
	
	String mediaUrl= cloudinaryService.uploadFile(advertisementsForm.getFile(), filename);
	advertise.setCloudinaryId(filename);
	advertise.setMediaUrl(mediaUrl);
	
	String contentType=advertisementsForm.getFile().getContentType();
	if(contentType.startsWith("video")) {
		advertise.setMediaType("VIDEO");
	}else {
		advertise.setMediaType("IMAGE");
	    	}
	   }
	   
	       
	       advertise.setAdvertisementsType(advertisementsForm.getAdvertisementsType());
	       advertise.setAbout(advertisementsForm.getAbout());
	       advertise.setBannerText(advertisementsForm.getBannerText());
	       
	   advertisementsService.updateAdvertisements(advertise);
	   
	Message message=Message.builder()
			.content("Slide Updated successfully")
			.type(MessageType.green)
			.build();
	
	session.setAttribute("message",message);
	
	return "redirect:/editor/advertisement/viewAdvertisement";	
	}catch(Exception e) {
		e.getMessage();
		return "editor/update_advertisement";
	        }
	}
	
	@RequestMapping("/advertisement/delete/{advertisementId}")
	public String deleteAdvertisement(@PathVariable String advertisementId,HttpSession session,
		
			Model model) {
		
		
		
		Advertisements advertise=advertisementsService.getByAdvertisementId(advertisementId).orElseThrow(()->new RuntimeException("SliderId Not Found"));
	 //delete old cloudinary file
	String cloudinaryId=advertise.getCloudinaryId();
	String type=advertise.getMediaType();
	
	try {
		advertisementsService.deleteAdvertisements(advertisementId);
		cloudinaryService.deleteCloudinaryFile(cloudinaryId,type);
	} catch (IOException e) {
		
		e.printStackTrace();
	}
	
	
	session.setAttribute("message", Message.builder()
	.content("Advertisement Deleted Successfully")
		    .type(MessageType.green)
		    .build());
	
	return"redirect:/editor/advertisement/viewAdvertisement";
	}
	
	
	
	@RequestMapping("/complainsResult")
	public String complainResultPostByPublic(Model model) {
		
		model.addAttribute("complainPage",complainService.getAllComplain());
		
		return "editor/view_complain";
	}
	
	
	
	@RequestMapping("/socialUrls/add")
	public String saveSocialMediaUrl(Model model) {
		
		SocialMediaUrlsForm socialUrlsForm=new SocialMediaUrlsForm();
		model.addAttribute("socialUrlsForm",socialUrlsForm);
		
		return"editor/add_socialMediaUrls";
	}
	
	@RequestMapping(value="/socialMediaUrls/add",method=RequestMethod.POST)
	public String processSocialMediaUrlsData(@Valid 
												@ModelAttribute("socialUrlsForm") SocialMediaUrlsForm socialMediaUrlsForm,
												BindingResult bindingResult,
									            HttpSession session,
									            Model model) {
		
	    // Validation
	if (bindingResult.hasErrors()) {
		session.setAttribute("message",Message.builder()
	.content("Please correct the following errors")
			.type(MessageType.red)
			.build());
	
		return"editor/add_socialMediaUrls";
	}
	
	SocialMediaUrls media=new SocialMediaUrls();
	
	try {
		EmployeeDetails employee=EmployeeHelper.getLoggedInEmployee();
		media.setEmployee(employee);
		media.setPostedBy(employee.getName());
	} catch (Exception e) {
		
		e.printStackTrace();
	}
	
	String mediaId=UUID.randomUUID().toString();
	
	// Save Original video on cloudinary
	MultipartFile emergencyFile = socialMediaUrlsForm.getEmergencyVideo();

	if (emergencyFile != null && !emergencyFile.isEmpty()) {

	    String cloudinaryUrl = cloudinaryService.uploadFile(emergencyFile, mediaId);
	    media.setEmergencyVideo(cloudinaryUrl);

	    String contentType = emergencyFile.getContentType();

	    if (contentType != null) {
	        if (contentType.startsWith("video/")) {
	        	media.setMediaType("VIDEO");
	        } else if (contentType.startsWith("image/")) {
	        	media.setMediaType("IMAGE");
	        }
	    }
	}
	
	media.setId(mediaId);
	media.setRegisterDate(LocalDate.now());
	media.setDateTime(LocalDateTime.now());
	media.setSubject(socialMediaUrlsForm.getSubject());
	media.setAddress(socialMediaUrlsForm.getAddress());
	media.setFacebookSortLink(socialMediaUrlsForm.getFacebookSortLink());
	media.setInstagramSortLink(socialMediaUrlsForm.getInstagramSortLink());
	media.setYoutubeSortLink(socialMediaUrlsForm.getYoutubeSortLink());
	media.setYoutubeLink(socialMediaUrlsForm.getYoutubeLink());
	media.setOtherLink(socialMediaUrlsForm.getOtherLink());
	
	
	
	try {
		
		socialMedia.saveSocialMediaUrlsLink(media);
		
		Message message = Message.builder()
		        .content("Urls Added Successfully")
		        .type(MessageType.green)
		        .build();
		
		session.setAttribute("message", message);
		return "redirect:/editor/socialUrls/add";
	}
	catch(Exception e) {
		
		model.addAttribute("socialUrlsForm",socialMediaUrlsForm);
		model.addAttribute("error",e.getMessage());
		
		return"editor/add_socialMediaUrls";
	}
		
	}
	
	// View And search Method For Videos and Links
	@RequestMapping("/viewAllVideos")
	public String moreVideos(
			@RequestParam(defaultValue="") String keyword,
			@RequestParam(value="page",defaultValue="0") int page,
			@RequestParam(value="size",defaultValue=AppConstants.PAGE_SIZE) int size,
			@RequestParam(value="sortBy",defaultValue="dateTime") String sortBy,
			@RequestParam(value="direction",defaultValue="desc") String direction,
			Model model) {
		
		//All Social Media Videos
		Page<SocialMediaUrls>socialMediaPage=socialMedia.getAll(size,page,sortBy,direction);
		
		Page<SocialMediaUrls>socialMediaSearchPage;
		socialMediaSearchPage=socialMedia.searchBySubjectOrAddress(keyword, keyword, page, size, sortBy, direction);
		
		
		String search = keyword == null ? "" : keyword.trim().toLowerCase();
	
		if (search.startsWith("latest") || search.startsWith("today")) {
	
			socialMediaSearchPage=socialMedia.searchByDateTime(LocalDateTime.now(), page, size, sortBy, direction);
	
		}
		
		if(socialMediaPage==null) {
			socialMediaPage=Page.empty();
		}
		
		if(socialMediaSearchPage==null) {
			socialMediaSearchPage=Page.empty();
		}
		 if (page < 0) {
		        page = 0;
		    }
		if(keyword==null || keyword.isBlank()) {
			
			model.addAttribute("socialMediaPage",socialMediaPage);
		}
		else {
			model.addAttribute("socialMediaPage",socialMediaSearchPage);
			
		}
		model.addAttribute("pageSize",AppConstants.PAGE_SIZE);
		return"editor/complainVideos";
	}
		
	//Delete Method
		
	@RequestMapping("deleteVideoOneByOne/{id}")
	public String deleteVideoOneByone(@PathVariable String id,HttpSession session,Model model) {
	
		SocialMediaUrls newUrl=socialMedia.getById(id).orElseThrow(()-> new RuntimeException("Not Found"));
		
		//Delete clodinary Video
		String mediaType=newUrl.getMediaType();
		
	
		
		
		
		try {
			
			if(mediaType!=null && !mediaType.isEmpty()) {
				cloudinaryService.deleteCloudinaryFile(id, mediaType);
				
				}
			
			socialMedia.deletSocilaMediaUrlsLink(id);
		}catch(Exception e) {
			model.addAttribute("message",e.getMessage());
		}
		
		session.setAttribute("message", Message.builder()
				.content("Videos  Deleted Successfully")
					    .type(MessageType.green)
					    .build());
		
		return"redirect:/editor/viewAllVideos";
		
	}
	
	@GetMapping("/updateAllVideos/{id}")
	public String updateVideos(@PathVariable String id, Model model) {
		
		SocialMediaUrlsForm socialUrlsForm=new SocialMediaUrlsForm();
		
			SocialMediaUrls oldUrl=socialMedia.getById(id).orElseThrow(()-> new RuntimeException("Not Found"));
			socialUrlsForm.setSubject(oldUrl.getSubject());
			socialUrlsForm.setAddress(oldUrl.getAddress());
			socialUrlsForm.setYoutubeLink(oldUrl.getYoutubeLink());
			socialUrlsForm.setYoutubeSortLink(oldUrl.getYoutubeSortLink());
			socialUrlsForm.setInstagramSortLink(oldUrl.getInstagramSortLink());
			socialUrlsForm.setFacebookSortLink(oldUrl.getFacebookSortLink());
			socialUrlsForm.setOtherLink(oldUrl.getOtherLink());
			
		model.addAttribute("socialUrlsForm",socialUrlsForm);
		model.addAttribute("id",id);
		return"editor/update_socialMediaUrls";
	}
	
	@RequestMapping(value="/socialMediaUrls/update/{id}",method=RequestMethod.POST)
	public String socialMediaUrlsUpdateProcessing(@Valid 
													@ModelAttribute SocialMediaUrlsForm socialUrlsForm,
													BindingResult bindingResult,HttpSession session,
													@PathVariable String id,
													Model model) {
		
		if(bindingResult.hasErrors()) {
			session.setAttribute("message", Message.builder()
					.content("Please correct the following errors ")
					.type(MessageType.red));
			
			return "editor/update_socialMediaUrls";
		}
		SocialMediaUrls newUrl=socialMedia.getById(id).orElseThrow(()-> new RuntimeException("Not Found"));
		
		// Cloudinary Video update
		MultipartFile emergencyFile = socialUrlsForm.getEmergencyVideo();
	
		
		newUrl.setDateTime(LocalDateTime.now());
		newUrl.setSubject(socialUrlsForm.getSubject());
		newUrl.setAddress(socialUrlsForm.getAddress());
		newUrl.setYoutubeLink(socialUrlsForm.getYoutubeLink());
		newUrl.setYoutubeSortLink(socialUrlsForm.getYoutubeSortLink());
		newUrl.setInstagramSortLink(socialUrlsForm.getInstagramSortLink());
		newUrl.setFacebookSortLink(socialUrlsForm.getFacebookSortLink());
		newUrl.setOtherLink(socialUrlsForm.getOtherLink());
		
		
		try {
			
			if (emergencyFile != null && !emergencyFile.isEmpty()) {
				
				//Delete old clodinary Video before new upload
				String mediaType=newUrl.getMediaType();
				
				if(mediaType!=null && !mediaType.isEmpty()) {
				cloudinaryService.deleteCloudinaryFile(id, mediaType);
				}
	
			    String cloudinaryUrl = cloudinaryService.uploadFile(emergencyFile, id);
			    newUrl.setEmergencyVideo(cloudinaryUrl);
	
			    String contentType = emergencyFile.getContentType();
	
			    if (contentType != null) {
			        if (contentType.startsWith("video/")) {
			        	newUrl.setMediaType("VIDEO");
			        } else if (contentType.startsWith("image/")) {
			        	newUrl.setMediaType("IMAGE");
			        }
			    }
			}
			socialMedia.saveSocialMediaUrlsLink(newUrl);
		    Message message = Message.builder()
		            .content("Updated Successfully")
		        .type(MessageType.green)
		        .build();
		
		session.setAttribute("message", message);
			
		return"redirect:/editor/viewAllVideos";
		}catch(Exception e) {
			
			model.addAttribute("socialUrlsForm",socialUrlsForm);
			model.addAttribute("error",e.getMessage());
			return "editor/update_socialMediaUrls";
		}
		
		
	}



@RequestMapping("/slidingText")
public String slidingTextsave(Model model) {
	SlidingTextForm form=new SlidingTextForm();
	model.addAttribute("slidingTextForm",form);

	
	return "editor/addSlidingText";
}

@RequestMapping(value="/slidingText/add",method=RequestMethod.POST)
public String processSlidingText(@Valid 
									@ModelAttribute("slidingTextForm") SlidingTextForm form,
									BindingResult bindingResult,
							        HttpSession session,
							        Model model) {
	
    // Validation
if (bindingResult.hasErrors()) {
	session.setAttribute("message",Message.builder()
.content("Please correct the following errors")
		.type(MessageType.red)
		.build());

	return"editor/addSlidingText";
}
	
	SlidingText newText= new SlidingText();
	
	newText.setText(form.getText());
	newText.setUrl(form.getUrl());
	
	
	try {
		slidingTextService.saveSlidingText(newText);
		Message message = Message.builder()
		        .content(" Add Successfully")
		        .type(MessageType.green)
		        .build();
		
		session.setAttribute("message", message);
		return "redirect:/editor/viewSlidingText";
		
	}catch(Exception e) {
		model.addAttribute("slidingTextForm",form);
		model.addAttribute("error",e.getMessage());
	}
	
	return "editor/addSlidingText";
}

@RequestMapping("/viewSlidingText")
public String viewSlidingText(Model model) {
	List<SlidingText> slidingText=slidingTextService.getAllSlidingText();
	model.addAttribute("slidingText",slidingText);
	
	return"editor/viewSlidingText";
}

@RequestMapping("/slidingText/edit/{id}")
public String editSlidingText(@PathVariable Long id,Model model) {
	SlidingTextForm form=new SlidingTextForm();
	
	SlidingText oldText=slidingTextService.getSlidingTextById(id).orElseThrow(()-> new RuntimeException("Not Found"));
	form.setText(oldText.getText());
	form.setUrl(oldText.getUrl());
	
	model.addAttribute("slidingTextForm",form);
	
	return"editor/updateSlidingText";
}

@RequestMapping(value="/slidingText/update/{id}",method=RequestMethod.POST)
public String updateSlidingText(@Valid 
								@ModelAttribute("slidingTextForm") SlidingTextForm form,
								BindingResult bindingResult,HttpSession session,
								@PathVariable Long id,
								Model model) {
	
    // Validation
if (bindingResult.hasErrors()) {
	session.setAttribute("message",Message.builder()
.content("Please correct the following errors")
		.type(MessageType.red)
		.build());

	return"editor/updateSlidingText";
}

SlidingText newText=slidingTextService.getSlidingTextById(id).orElseThrow(()-> new RuntimeException("Not Found"));
newText.setText(form.getText());
newText.setUrl(form.getUrl());

try {
	slidingTextService.updateSlidingText(newText);
	Message message = Message.builder()
	        .content(" Updated Successfully")
	        .type(MessageType.green)
	        .build();
	
	session.setAttribute("message", message);
	return "redirect:/editor/viewSlidingText";
	
}catch(Exception e) {
	model.addAttribute("slidingTextForm",form);
	model.addAttribute("error",e.getMessage());
}

	return"editor/updateSlidingText";
}

@RequestMapping("/slidingText/delete/{id}")
public String deleteSlidingText(@PathVariable Long id,HttpSession session ) {
	
	slidingTextService.deleteSlidingText(id);
	Message message = Message.builder()
	        .content(" Deleted Successfully")
	        .type(MessageType.green)
	        .build();
	
	session.setAttribute("message", message);
	return "redirect:/editor/viewSlidingText";
	
	
}



@RequestMapping("/liveUrl")
public String saveLiveUrl(Model model) {
	LiveForm liveForm=new LiveForm();
	
model.addAttribute("liveForm",liveForm);
	return"editor/addLiveUrl";
}

@RequestMapping(value="/liveUrl/add",method=RequestMethod.POST)
public String processingLiveUrlForm(@Valid 
									@ModelAttribute("liveForm") LiveForm liveForm,
									BindingResult bindingResult,HttpSession session,
									
									Model model) {
	
    // Validation
if (bindingResult.hasErrors()) {
	session.setAttribute("message",Message.builder()
.content("Please correct the following errors")
		.type(MessageType.red)
		.build());

	return"editor/addLiveUrl";
		
	
}

Live url=new Live();
url.setLiveUrl(liveForm.getLiveUrl());

try {
	liveService.saveLiveUrl(url);
	Message message = Message.builder()
	        .content(" Add Live Url Successfully")
	        .type(MessageType.green)
	        .build();
	
	session.setAttribute("message", message);
	return "redirect:/editor/viewLiveUrl";
	
}catch(Exception e) {
	model.addAttribute("liveForm",liveForm);
	model.addAttribute("error", e.getMessage());
}

return "editor/addLiveUrl";	
}

@RequestMapping("/viewLiveUrl")
public String viewLiveUrl(Model model) {
	
List<Live>liveUrl=	liveService.getLiveUrl();
model.addAttribute("liveUrl",liveUrl);

return"editor/viewLiveUrl";
	
}

@RequestMapping("/liveUrl/delete/{id}")
public String deleteLiveUrl(@PathVariable Long id,HttpSession session) {
	
	liveService.deleteLiveUrl(id);
	Message message = Message.builder()
	        .content(" Delete Live Url Successfully")
	        .type(MessageType.green)
	        .build();
	session.setAttribute("message", message);
	return "redirect:/editor/viewLiveUrl";
	
}

  
// ======================================================
// CATEGORY PAGE
// ======================================================

@GetMapping("/category")
public String aimsCategoryPage(Model model) {

    model.addAttribute(
            "categories",
            categoryService.getAll()
    );



    return "editor/content-category";
}

@RequestMapping("/category/{id}")
public String getCategoryById(@PathVariable Long id,Model model) {
	
    ContentCategory category = categoryService.findById(id);

    if (category == null) {
        return "redirect:/editor/category";
    }
    
    model.addAttribute( "categories", categoryService.getAll());
  

    model.addAttribute("category",category);
    

    return "editor/content-category";
}

// ======================================================
// ADD CATEGORY
// ======================================================
@PostMapping("/category/add")
public String addAimsCategory(
        @RequestParam("date") Date date,
        @RequestParam("day") String day) {

    // Check duplicate date
    if (categoryService.isExistContent(date)) {

        // Duplicate found
        return "redirect:/editor/category?error=duplicate";
    }

    // Validate input
    if (date != null
            && day != null
            && !day.trim().isEmpty()) {

        ContentCategory category =
                ContentCategory.builder()
                        .date(date)
                        .day(day.trim())
                        .build();

        categoryService.save(category);
    }

    return "redirect:/editor/category";
}

// ======================================================
// UPDATE CATEGORY
// ======================================================

@PostMapping("/category/update")
public String updateAimsCategory(
        @RequestParam("id") Long id,
        @RequestParam("date") Date date,
        @RequestParam("day") String day,HttpSession session) {
	
    ContentCategory category =
            categoryService.findById(id);
	
    // Check duplicate date
    if (categoryService.isExistContent(date)) {
    	
    	Message message = Message.builder()
    	        .content("Category All Ready Presented")
    	        .type(MessageType.red)
    	        .build();
    	
    	session.setAttribute("message", message);
        // Duplicate found
    	return "redirect:/editor/category/"+category.getId();
    }


    if (category == null) {

        throw new RuntimeException(
                "Category not found with id: " + id
        );
    }



    // UPDATE DAY

    if (day != null
            && !day.trim().isEmpty()) {

        category.setDay(day.trim());
        category.setDate(date);
    }

	Message message = Message.builder()
	        .content("Category Updated Successfully")
	        .type(MessageType.green)
	        .build();
	
	session.setAttribute("message", message);
    categoryService.save(category);


    return "redirect:/editor/category/"+category.getId();
}

// ======================================================
// ADD SUBCATEGORY
// ======================================================

@PostMapping("/category/subcategory/add")
public String addAimsSubCategory(
        @RequestParam("categoryId") Long categoryId,
        @RequestParam("name") String name,HttpSession session) {

    ContentCategory category =
            categoryService.findById(categoryId);
	
    if (name != null
            && !name.trim().isEmpty()) {




        if (category == null) {

            throw new RuntimeException(
                    "Category not found with id: "
                    + categoryId
            );
        }


        ContentSubCategory subCategory =
                ContentSubCategory.builder()
                        .name(name.trim())
                        .category(category)
                        .build();


        subCategoryService.saveSubCategory(
                subCategory
        );
    	Message message = Message.builder()
    	        .content("SubCategory added")
    	        .type(MessageType.green)
    	        .build();
    	
    	session.setAttribute("message", message);
    }
    return "redirect:/editor/category/"+category.getId();


}


// ======================================================
// UPDATE SUBCATEGORY
// ======================================================

@PostMapping("/category/subcategory/update")
public String updateSubCategory(
        @RequestParam("id") Long id,
        @RequestParam("name") String name,HttpSession session) {


    ContentSubCategory subCategory =
            subCategoryService.getById(id);




    if (name != null
            && !name.trim().isEmpty()) {

        subCategory.setName(name.trim());
    }

	Message message = Message.builder()
	        .content("SubCategory Updated")
	        .type(MessageType.green)
	        .build();
	
	session.setAttribute("message", message);
    subCategoryService.saveSubCategory(subCategory);


    return "redirect:/editor/category/"+subCategory.getCategory().getId();
}


// ======================================================
// GET SUBCATEGORIES ADVERTISEMENTS AND IMPORTANT NEWS TEXT
// ======================================================
@RequestMapping("/category/subcategory/advertisement/{id}")
public String subcategoryAdvertisements(@PathVariable Long id,Model model) {
	
	ContentSubCategory subCategory = subCategoryService.getById(id);
	        

	model.addAttribute("subCategory", subCategory);
	
	return"editor/subcategoryAdvertisementList";
	
}

// ======================================================
// GET SUBCATEGORIES ADVERTISEMENTS UPDATE
// ======================================================
@RequestMapping("/subcategory/advertisement/update/{id}")
public String subcategoryAdvertisementsUpdate(@PathVariable Long id,Model model) {
	
	ContentSubCategory subCategory = subCategoryService.getById(id);
	
	SubCategoryAdvertisementForm advertisementForm=new SubCategoryAdvertisementForm();
	
	advertisementForm.setName(subCategory.getName());
	advertisementForm.setLongFrameAdvertisement(subCategory.getLongFrameAdvertisement());
	advertisementForm.setSortFrameAdvertisement1(subCategory.getSortFrameAdvertisement1());
	advertisementForm.setSortFrameAdvertisement2(subCategory.getSortFrameAdvertisement2());
	
	advertisementForm.setImportantText1(subCategory.getImportantText1());
	advertisementForm.setImportantText2(subCategory.getImportantText2());
	advertisementForm.setImportantText3(subCategory.getImportantText3());
	
	model.addAttribute("subCategoryForm", advertisementForm);
	
	return"editor/updateSubCategoryAdvertisements";
	
}


// ======================================================
// GET SUBCATEGORIES ADVERTISEMENTS UPDATE Process
// ======================================================
@RequestMapping(value="/subcategory/advertisement/update/{id}",method=RequestMethod.POST)
public String subcategoryAdvertisementsUpdateProcess(@PathVariable Long id,
													@ModelAttribute("subCategoryForm") SubCategoryAdvertisementForm subCategoryForm,
													BindingResult bindingResult,HttpSession session,
													Model model) {
	
    // Validation
if (bindingResult.hasErrors()) {
	session.setAttribute("message",Message.builder()
.content("Please correct the following errors")
		.type(MessageType.red)
		.build());

	return"editor/updateSubCategoryAdvertisements";
}
	
	ContentSubCategory subCategory = subCategoryService.getById(id);
	subCategory.setId(id);
	subCategory.setName(subCategoryForm.getName());
	subCategory.setLongFrameAdvertisement(subCategoryForm.getLongFrameAdvertisement());
	subCategory.setSortFrameAdvertisement1(subCategoryForm.getSortFrameAdvertisement1());
	subCategory.setSortFrameAdvertisement2(subCategoryForm.getSortFrameAdvertisement2());
	
	subCategory.setImportantText1(subCategoryForm.getImportantText1());
	subCategory.setImportantText2(subCategoryForm.getImportantText2());
	subCategory.setImportantText3(subCategoryForm.getImportantText3());
	
	try {
		subCategoryService.updateSubCategory(subCategory);
		
		Message message = Message.builder()
		        .content(" Updated Successfully")
		        .type(MessageType.green)
		        .build();
		
		session.setAttribute("message", message);
		return "redirect:/editor/subcategory/advertisement/update/{id}";
		
	}catch(Exception e) {
		model.addAttribute("subCategoryForm",subCategoryForm);
		model.addAttribute("error",e.getMessage());
	}
	return"editor/updateSubCategoryAdvertisements";
	
}



// ======================================================
// GET SUBCATEGORIES BY CATEGORY
// ======================================================

@GetMapping("/category/subcategories/{categoryId}")
@ResponseBody
public List<Map<String, Object>> getSubCategories(
        @PathVariable("categoryId") Long categoryId) {


    List<ContentSubCategory> subCategories =
            subCategoryService
                    .getByCategoryId(
                            categoryId
                    );


    return subCategories
            .stream()
            .map(sub -> {

                Map<String, Object> map =
                        new HashMap<>();


                map.put(
                        "id",
                        sub.getId()
                );


                map.put(
                        "name",
                        sub.getName()
                );


                return map;

            })
            .toList();
}


// ======================================================
// DELETE CATEGORY
// ======================================================

@GetMapping("/category/delete/{id}")
public String deleteCategory(
        @PathVariable("id") Long id) {


    ContentCategory category =
            categoryService.findById(id);


    if (category == null) {

        throw new RuntimeException(
                "Category not found with id: " + id
        );
    }


    categoryService.delete(id);


    return "redirect:/editor/category";
}


// ======================================================
// DELETE SUBCATEGORY
// ======================================================

@GetMapping("/category/subcategory/delete/{id}")
public String deleteSbCategory(
        @PathVariable("id") Long id,HttpSession session) {


    ContentSubCategory subCategory =
            subCategoryService.getById(id);


    subCategoryService.deleteSubCategory(id);

	Message message = Message.builder()
	        .content("SubCategory Deleted  ")
	        .type(MessageType.green)
	        .build();
	
	session.setAttribute("message", message);
    return "redirect:/editor/category/"+subCategory.getCategory().getId();
}





// =========================================================
// ARTICLE LIST
// GET /editor/article/list
// =========================================================


    // =========================================================
    // ADD ARTICLE FORM
    // GET /editor/article/add
    // =========================================================

@GetMapping("/category/subcategory/article/add/{id}")
public String addArticleForm(@PathVariable Long id,Model model) {

    ArticleForm articleForm = new ArticleForm();

    model.addAttribute("articleForm", articleForm);

    List<ContentCategory> allCategories = categoryService.getAll();

    LocalDate today = LocalDate.now();

    List<ContentCategory> categories = allCategories.stream()
            .filter(category -> category.getDate() != null)
            .filter(category ->
                    !category.getDate().toLocalDate().isBefore(today)
            )
            .toList();

    model.addAttribute("categories", categories);
    model.addAttribute("subCategoryId",id);

    return "editor/article-add";
}

	// =========================================================
	// SAVE ARTICLE
	// POST /editor/article/save
	// =========================================================


@PostMapping("article/save/{subCategoryId}")
public String saveArticle(
        @Valid @ModelAttribute("articleForm") ArticleForm articleForm,
        @PathVariable("subCategoryId") Long subCategoryId,
        BindingResult bindingResult,
        HttpSession session,
        Authentication authentication,
        Model model)  {

    // =====================================================
    // VALIDATION
    // =====================================================

if (bindingResult.hasErrors()) {

    session.setAttribute(
            "message",
            Message.builder()
                    .content("Please correct the following errors")
                    .type(MessageType.red)
                    .build()
    );


    return "editor/article-add";
}

    Article article = new Article();

    String fileName = UUID.randomUUID().toString();


    // =====================================================
    // SUBCATEGORY
    // =====================================================
    ContentSubCategory subCategory =
            subCategoryService
                    .getById(subCategoryId);
    subCategory.setEnable(true);
    article.setSubCategory(subCategory);
    
    
    // =====================================================
    // Advertisement
    // =====================================================
    
    article.setMainAdvertisementUrl(articleForm.getMainAdvertisementUrl());
    
    article.setSubAdvertisementUrl1(articleForm.getSubAdvertisementUrl1());
    
    article.setSubAdvertisementUrl2(articleForm.getSubAdvertisementUrl2());
    
    
    
    
    // =====================================================
    // MAIN FRAME IMAGE
    // =====================================================    

    if (articleForm.getMainFrameImageFile() != null && !articleForm.getMainFrameImageFile().isEmpty()) {

        String imageId = "mainFrameImage_" + fileName;
        
        String fileUrl = cloudinaryService.uploadFile(articleForm.getMainFrameImageFile(),imageId);
        article.setMainFrameCloudinaryid(imageId);
        article.setMainFrameImageUrl(fileUrl);


    }

    
    
    // =====================================================
    // AUTHOR
    // =====================================================

    if (authentication != null
            && authentication.isAuthenticated()) {

        EmployeeDetails employee =
                employeeService
                        .getEmployeeByEmail(authentication.getName())
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "Employee not found"
                                )
                        );

        article.setAuthor(employee);
    }


    // =====================================================
    // ARTICLE
    // =====================================================
    //Start Main Article if
if(articleForm.getContent()!=null && !articleForm.getContent().isEmpty()) {
    article.setArticleId("ART-" + System.currentTimeMillis() );

    article.setArticleNo(articleForm.getArticleNo());
    article.setTitle(articleForm.getTitle() );

    article.setShortDescription(articleForm.getShortDescription());

    article.setContentType(articleForm.getContentType() );

    article.setContent(articleForm.getContent());

    article.setReviewRemarks(null);
    article.setReviewedAt(null);
    article.setReviewedBy(null);
    // =====================================================
    // SLUG
    // =====================================================

    if (articleForm.getSlug() == null || articleForm.getSlug().isBlank()) {

        article.setSlug(generateSlug(articleForm.getTitle()));

    } else {

        article.setSlug(articleForm.getSlug());
    }


    // =====================================================
    // STATUS
    // =====================================================

    article.setStatus( articleForm.getStatus());
    
    String status = articleForm.getStatus().toLowerCase();

    if (status.equals("draft")) {

        article.setApprovalStatus(ArticleApprovalStatus.NOT_SUBMITTED);

    } else {

        article.setApprovalStatus(ArticleApprovalStatus.PENDING);

    }

    // =====================================================
    // CREATED / PUBLISHED DATE
    // =====================================================

    LocalDateTime now = LocalDateTime.now();

    article.setCreatedAt(now);
    article.setPublishedAt(now);
 

    // =====================================================
    // BREAKING NEWS
    // =====================================================

    article.setBreakingNews( Boolean.TRUE.equals(articleForm.getBreakingNews()));


    // =====================================================
    // FEATURED
    // =====================================================

    article.setFeatured( Boolean.TRUE.equals(articleForm.getFeatured()));


    // =====================================================
    // IMAGE
    // =====================================================

    if (articleForm.getImageFile() != null && !articleForm.getImageFile().isEmpty()) {

        String imageId = "image_" + fileName;

        String fileUrl = cloudinaryService.uploadFile( articleForm.getImageFile(),imageId);

        article.setImageCloudinaryId(imageId);

        article.setMediaType("IMAGE");

        article.setImageUrl(fileUrl);

        article.setCaption(articleForm.getCaption());
    }


    // =====================================================
    // URLS
    // =====================================================

    article.setMainUrl(articleForm.getMainUrl());
    
    article.setEmbedMainUrl(SocialMediaUrlUtil.youtubeEmbedUrl(articleForm.getMainUrl()));

    article.setSubUrl1(articleForm.getSubUrl1());

    article.setSubUrl2(articleForm.getSubUrl2());

    article.setSubUrl3( articleForm.getSubUrl3());

    article.setSubUrl4(articleForm.getSubUrl4());


    // =====================================================
    // SEO
    // =====================================================

    article.setSeoTitle( articleForm.getSeoTitle());

    article.setSeoDescription(articleForm.getSeoDescription());

    article.setKeywords(articleForm.getKeywords() );

    article.setCanonicalUrl(articleForm.getCanonicalUrl());

    article.setMetaRobots(articleForm.getMetaRobots());
// End if
}


    // =====================================================
    // SAVE
    // =====================================================

    try {

        articleService.saveArticle(article);

        session.setAttribute(
                "message",
                Message.builder()
                        .content("Article Added Successfully")
                        .type(MessageType.green)
                        .build()
        );

        return "redirect:/editor/category/subcategory/articles/"+subCategory.getId();

    } catch (Exception e) {

        e.printStackTrace();

        List<ContentCategory> categories =
                categoryService.getAll();

        model.addAttribute(
                "categories",
                categories
        );

        model.addAttribute(
                "error",
                e.getMessage()
        );

        model.addAttribute(
                "articleForm",
                articleForm
        );

        return "editor/article-add";
    }
}

    // =========================================================
    // VIEW ARTICLE
    // GET /editor/article/view/{id}
    // =========================================================

    @GetMapping("/category/subcategory/articles/{id}")
    public String viewArticle(
            @PathVariable Long id,
            Model model) {


      List  <Article> articles = articleService.getArticlesBySubCategory(id);
      
       model.addAttribute("articles",articles);
       model.addAttribute("subCategory",subCategoryService.getById(id));
       
        return "editor/article-list";
    }


    // =========================================================
    // UPDATE FORM
    // GET /editor/article/update/{id}
    // =========================================================

@GetMapping("article/update/{id}")
public String updateArticleForm(
        @PathVariable Long id,
        Model model) {

 
	Article article = articleService.getArticleById(id);
	

 
	
    // =========================================================
    // GET ARTICLE
    // =========================================================


    if (article == null) {
        throw new RuntimeException("Article not found with id: " + id);
    }


    // =========================================================
    // CREATE FORM
    // =========================================================

    ArticleForm articleForm = new ArticleForm();


    // =========================================================
    // CATEGORY / SUBCATEGORY
    // =========================================================

    if (article.getSubCategory() != null) {

        // Existing SubCategory
        Long subCategoryId =
                article.getSubCategory().getId();

        

        // Existing Category
        if (article.getSubCategory().getCategory() != null) {

            Long categoryId =
                    article.getSubCategory()
                           .getCategory()
                           .getId();

           

        }
    }


    // =========================================================
    // BASIC INFORMATION
    // =========================================================



    articleForm.setArticleNo(article.getArticleNo());
    articleForm.setTitle(article.getTitle());
    articleForm.setSlug(article.getSlug());
    articleForm.setContentType(article.getContentType());
    articleForm.setShortDescription(article.getShortDescription());
    articleForm.setContent(article.getContent());
    articleForm.setStatus(article.getStatus());

    articleForm.setBreakingNews(
            article.getBreakingNews()
    );

    articleForm.setFeatured(
            article.getFeatured()
    );


    
    
    // =====================================================
    // Advertisement
    // =====================================================
    
    articleForm.setMainAdvertisementUrl(article.getMainAdvertisementUrl());
    
    articleForm.setSubAdvertisementUrl1(article.getSubAdvertisementUrl1());
    
    articleForm.setSubAdvertisementUrl2(article.getSubAdvertisementUrl2());

    
    
    // =========================================================
    // MEDIA
    // =========================================================

    articleForm.setMainFrameImagePreviewUrl(
            article.getMainFrameImageUrl()
    );

    articleForm.setImagePreviewUrl(
            article.getImageUrl()
    );

    articleForm.setMainUrl(
            article.getMainUrl()
    );

    articleForm.setSubUrl1(
            article.getSubUrl1()
    );

    articleForm.setSubUrl2(
            article.getSubUrl2()
    );

    articleForm.setSubUrl3(
            article.getSubUrl3()
    );

    articleForm.setSubUrl4(
            article.getSubUrl4()
    );

    articleForm.setCaption(
            article.getCaption()
    );


    // =========================================================
    // SEO
    // =========================================================

    articleForm.setSeoTitle(
            article.getSeoTitle()
    );

    articleForm.setSeoDescription(
            article.getSeoDescription()
    );

    articleForm.setKeywords(
            article.getKeywords()
    );

    articleForm.setCanonicalUrl(
            article.getCanonicalUrl()
    );

    articleForm.setMetaRobots(
            article.getMetaRobots()
    );





    // =========================================================
    // MODEL
    // =========================================================

    model.addAttribute("articleForm",articleForm);

    model.addAttribute("categories",categoryService.getAll());
    
    model.addAttribute("subCategories",subCategoryService.getAll());

    model.addAttribute("id",id);


    return "editor/article-update";
}


	// =========================================================
	// UPDATE ARTICLE
	// POST /editor/article/update
	// =========================================================

	@PostMapping("article/update/{id}")
    public String updateProcessArticle(
					    		@Valid @ModelAttribute("articleForm") ArticleForm articleForm,
					    		@PathVariable Long id,
					            
					            BindingResult bindingResult,
					            HttpSession session,
					            Authentication authentication,Model model) throws IOException {

if (bindingResult.hasErrors()) {
    session.setAttribute(
            "message",
            Message.builder()
                    .content("Please correct the following errors")
                    .type(MessageType.red)
                    .build() );
    
    return "editor/article-update";
}

    Article article = articleService.getArticleById(id);

    String fileName = UUID.randomUUID().toString();

    Long subCategoryId = article.getSubCategory().getId();

    // =====================================================
    // AUTHOR
    // =====================================================

    if (authentication != null && authentication.isAuthenticated()) {

        EmployeeDetails employee = employeeService.getEmployeeByEmail(authentication.getName())
                        .orElseThrow(() -> new RuntimeException("Employee not found") );

        article.setAuthor(employee);
    }


    // =====================================================
    // ARTICLE
    // =====================================================
    article.setArticleNo(articleForm.getArticleNo());
    
    article.setTitle(articleForm.getTitle());

    article.setShortDescription(articleForm.getShortDescription());

    article.setContentType(articleForm.getContentType());

    article.setContent(articleForm.getContent());


    // =====================================================
    // SLUG
    // =====================================================

    if (articleForm.getSlug() == null || articleForm.getSlug().isBlank()) {

        article.setSlug(generateSlug(articleForm.getTitle()) );

    } else {
        article.setSlug(articleForm.getSlug() );
    }


    // =====================================================
    // ARTICLE STATUS AND APPROVAL STATUS
    // =====================================================

    article.setStatus(articleForm.getStatus());

    String status = articleForm.getStatus().toLowerCase();

    if (status.equals("draft")) {

        article.setApprovalStatus(ArticleApprovalStatus.NOT_SUBMITTED);

    } else {

        article.setApprovalStatus(ArticleApprovalStatus.PENDING);

    }
    
    // =====================================================
    // UPDATED DATE
    // =====================================================
    LocalDateTime now = LocalDateTime.now();

    article.setUpdatedAt(now);
    

    // =====================================================
    // BREAKING NEWS
    // =====================================================

    article.setBreakingNews(Boolean.TRUE.equals( articleForm.getBreakingNews()));


    // =====================================================
    // FEATURED
    // =====================================================

    article.setFeatured(Boolean.TRUE.equals( articleForm.getFeatured()));
    
    // =====================================================
    // MAIN FRAME IMAGE
    // =====================================================

    if (articleForm.getMainFrameImageFile() != null
            && !articleForm.getMainFrameImageFile().isEmpty()) {
    	
    	cloudinaryService.deleteCloudinaryFile(article.getMainFrameCloudinaryid(),"IMAGE");
    	
        String imageId = "mainFrameImage_" + fileName;
        
        String fileUrl = cloudinaryService.uploadFile(articleForm.getMainFrameImageFile(),imageId);
        article.setMainFrameCloudinaryid(imageId);

        article.setMainFrameImageUrl(fileUrl);

    }


    // =====================================================
    // IMAGE
    // =====================================================

    if (articleForm.getImageFile() != null && !articleForm.getImageFile().isEmpty()) {
    	
    	cloudinaryService.deleteCloudinaryFile(article.getImageCloudinaryId(), article.getMediaType());
        String imageId ="image_" + fileName;

        String fileUrl = cloudinaryService.uploadFile(articleForm.getImageFile(),imageId);

        article.setImageCloudinaryId(imageId);

        article.setMediaType("IMAGE");

        article.setImageUrl(fileUrl);

        article.setCaption( articleForm.getCaption());
    }

    
    // =====================================================
    // Advertisement
    // =====================================================
    
    article.setMainAdvertisementUrl(articleForm.getMainAdvertisementUrl());
    
    article.setSubAdvertisementUrl1(articleForm.getSubAdvertisementUrl1());
    
    article.setSubAdvertisementUrl2(articleForm.getSubAdvertisementUrl2());

    // =====================================================
    // Media
    // =====================================================

    article.setMainUrl(articleForm.getMainUrl());
    
    article.setEmbedMainUrl(SocialMediaUrlUtil.youtubeEmbedUrl(articleForm.getMainUrl()));

    article.setSubUrl1(articleForm.getSubUrl1());

    article.setSubUrl2(articleForm.getSubUrl2());

    article.setSubUrl3(articleForm.getSubUrl3());

    article.setSubUrl4(articleForm.getSubUrl4());


    // =====================================================
    // SEO
    // =====================================================

    article.setSeoTitle(articleForm.getSeoTitle());

    article.setSeoDescription(articleForm.getSeoDescription());

    article.setKeywords(articleForm.getKeywords());

    article.setCanonicalUrl(articleForm.getCanonicalUrl());

    article.setMetaRobots(articleForm.getMetaRobots());




    // =====================================================
    // SAVE
    // =====================================================

    try {

        articleService.updateArticle(id, article);

        session.setAttribute(
                "message",
                Message.builder()
                        .content("Article Updated Successfully")
                        .type(MessageType.green)
                        .build()
        );

        return "redirect:/editor/category/subcategory/articles/"+subCategoryId;

    } catch (Exception e) {


        List<ContentCategory> categories =categoryService.getAll();

        model.addAttribute("categories",categories);
        
        model.addAttribute("subCategories",subCategoryService.getAll());

        model.addAttribute("error",e.getMessage());

        model.addAttribute("articleForm",articleForm);

        return "editor/article-update";
    }
    
    
    
    }


    // =========================================================
    // DELETE
    // POST /editor/article/delete/{id}
    // =========================================================

    @RequestMapping("article/delete/{id}")
    public String deleteArticle(@PathVariable Long id,HttpSession session,Model model) {
	    
    	Article article=articleService.getArticleById(id);
    	
    	if (article.getMainFrameImageUrl() != null && !article.getMainFrameImageUrl().isEmpty()) {
    		
    		try {
    			cloudinaryService.deleteCloudinaryFile(article.getMainFrameCloudinaryid(),"IMAGE");
    		} catch (IOException e) {
    			model.addAttribute("error",e.getMessage());
    		}
    	} 	
  
    	
        if (article.getImageUrl() != null && !article.getImageUrl().isEmpty()) {
        	
        	try {
				cloudinaryService.deleteCloudinaryFile(article.getImageCloudinaryId(), article.getMediaType());
			} catch (IOException e) {
				model.addAttribute("error",e.getMessage());
			}
        } 	
    	
    	articleService.deleteArticle(id);

        session.setAttribute(
                "message",
                Message.builder()
                        .content("Article Deleted Successfully")
                        .type(MessageType.green)
                        .build());

        return "redirect:/editor/article/list";
    }


    // =========================================================
    // PUBLIC ARTICLE
    // GET /article/{slug}
    // =========================================================

    @GetMapping("article/public/{slug}")
    public String publicArticle(

            @PathVariable String slug,

            Model model) {


        Article article =
                articleService
                    .getArticleBySlug(slug);


        if ("PUBLISHED".equalsIgnoreCase(
                article.getStatus())) {

            articleService.increaseViewCount(
                    article.getId()
            );
        }


        model.addAttribute(
                "article",
                article
        );


        return "article/article-detail";
    }


    // =========================================================
    // SLUG GENERATOR
    // =========================================================

    private String generateSlug(
            String title) {


        if (title == null) {

            return "article-" +
                    System.currentTimeMillis();
        }


        return title
                .toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }

    
    
    
    }