package com.wissen.tpu.service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import com.wissen.tpu.dto.GetMatchedDetails;
import com.wissen.tpu.dto.MatchedDetails;
import com.wissen.tpu.dto.RetypePasswod;
import com.wissen.tpu.dto.VerifierAuditRequest;
import com.wissen.tpu.entity.VerifierAudit;
import com.wissen.tpu.entity.VerifierUser;
import com.wissen.tpu.repository.VerifierAuditRepository;
import com.wissen.tpu.repository.VerifierRepository;
import com.wissen.tpu.sms.UserOTP;
import com.wissen.tpu.utils.Utils;

@Service
public class VerifierService {

	private static final Log logger = LogFactory.getLog(VerifierService.class);
	@Autowired
	private VerifierRepository repository;
	@Autowired
	VerifierAuditRepository auditRepo;
	@Autowired
	Utils utils;
	@Autowired
	UserOTP otpGenerator;

//	@Autowired
//	private PasswordEncoder passwordEncoder;
//
//	public String login(String code, String password) {
//		Verifier user = repository.findByCode(code);
//		if (user == null) {
//			return "User not found";
//		}
//
//		if (!passwordEncoder.matches(password, user.getPassword())) {
//			return "Invalid password";
//		}
//
////		if (!user.isPasswordChanged()) {
////			return "Default password, please change your password";
////		}
//
//		return "Login successful";
//	}
//
//	public String changePassword(String code, String oldPassword, String newPassword) {
//		Verifier user = repository.findByCode(code);
//		if (user == null) {
//			return "User not found";
//		}
//
//		if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
//			return "Invalid old password";
//		}
//
//		user.setPassword(passwordEncoder.encode(newPassword));
//		user.setPasswordChanged(true);
//		repository.save(user);
//
//		return "Password changed successfully";
//	}
//
//	public String generateBcrypt(String text) {
//
//		return passwordEncoder.encode(text);
//	}

//	public List<MatchedDetails> getPensionersByVerifyingOfficerCode(String verifyingOfficerCode) {
//		List<Object[]> result = repository.findPensionersByVerifyingOfficerCode(verifyingOfficerCode);
//
//		List<MatchedDetails> detailsList = new ArrayList<>();
//
//		for (Object[] row : result) {
//			MatchedDetails details = new MatchedDetails();
//			details.setPensionerId(row[0] != null ? row[0].toString() : null);
//			details.setPpoId(row[1] != null ? row[1].toString() : null);
//			details.setPensionerName(row[2] != null ? row[2].toString() : null);
//			details.setDOB(row[3] != null ? row[3].toString() : null);
//			details.setPensionerType(row[4] != null ? row[4].toString() : null);
//			details.setMobile(row[5] != null ? row[5].toString() : null);
//			details.setDgStatus(row[6] != null ? row[6].toString() : null);
//			details.setPhotoMatchStatus(row[7] != null ? row[7].toString() : null);
//			details.setStatus(row[8] != null ? row[8].toString() : null);
//
//			detailsList.add(details);
//		}
//
//		return detailsList;
//	}

	public List<GetMatchedDetails> getPensionersByVerifyingOfficerCode(String verifyingOfficerCode, String dept) {
		List<Object[]> result = repository.findPensionersByVerifyingOfficerCode(verifyingOfficerCode, dept);

		List<GetMatchedDetails> detailsList = new ArrayList<>();

		for (Object[] row : result) {
			GetMatchedDetails details = new GetMatchedDetails();
			details.setPensionerId(row[0] != null ? row[0].toString() : null);

			details.setPensionerName(row[1] != null ? row[1].toString() : null);

			details.setPensionerType(row[2] != null ? row[2].toString() : null);

			details.setStatus(row[3] != null ? row[3].toString() : null);
			details.setSubmittedDate(row[4] != null ? row[4].toString() : null);

			detailsList.add(details);
		}

		return detailsList;
	}

	public List<MatchedDetails> getPensionersByPensionerId(String pensionerId, String dept,
			String verifyingOfficerCode) {
		List<Object[]> result = repository.findPensionersByPensionerIdAndStatus(pensionerId, dept,
				verifyingOfficerCode);

		List<MatchedDetails> detailsList = new ArrayList<>();

		for (Object[] row : result) {
			MatchedDetails details = new MatchedDetails();
			String penId = row[0] != null ? row[0].toString() : null;
			String depCode = row[9] != null ? row[9].toString() : null;
			String uuid = row[8] != null ? row[8].toString() : null;

			String departmentPhoto = utils.getPensionerImageAsBase64PNG(depCode, "0" + pensionerId);
			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64PNG(depCode, pensionerId);
			}
			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64JPG(depCode, "0" + pensionerId);

			}
			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64JPG(depCode, pensionerId);

			}

			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64JPEG(depCode, "0" + pensionerId);

			}
			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64JPEG(depCode, pensionerId);

			}

			details.setDepartmentPhoto(departmentPhoto);
			String inputPhoto = null;
			try {

				inputPhoto = utils.getImageByUuid(uuid, penId);
			} catch (Exception e) {
			}
			details.setPensionerId(row[0] != null ? row[0].toString() : null);
			details.setPpoId(row[1] != null ? row[1].toString() : null);
			details.setPensionerName(row[2] != null ? row[2].toString() : null);
			details.setMobile(row[3] != null ? row[3].toString() : null);

			details.setPhotoMatchStatus(row[4] != null ? row[4].toString() : null);
			details.setPhotoMatchScore(row[5] != null ? row[5].toString() : null);

			details.setDgStatus(row[6] != null ? row[6].toString() : null);

			details.setStatus(row[7] != null ? row[7].toString() : null);
			// details.setInputPhoto(row[7] != null ? row[7].toString() : null);
			details.setInputPhoto(inputPhoto);
			details.setDepartmentName(row[9] != null ? row[9].toString() : null);

			details.setPensionerType(row[10] != null ? row[10].toString() : null);
			details.setUnitCode(row[11] != null ? row[11].toString() : null);

			details.setSubmittedDate(row[12] != null ? row[12].toString() : null);
			detailsList.add(details);
		}

		return detailsList;
	}

	public void saveVerifierLog(VerifierAuditRequest request) {
		VerifierAudit entity = new VerifierAudit();
		BeanUtils.copyProperties(request, entity);

		String verifierStatus = request.getVerifierStatus();

		int n = repository.updateVerifierStatusByPensionerId(verifierStatus, request.getReMark(),
				request.getPensionerId(), request.getDepartment());
		entity.setIsUpdatedReg(n);
		auditRepo.save(entity);

	}

	public VerifierUser authenticateVerifier(String code, String password) {
		logger.info("Authenticating verifier with code: " + code);

		VerifierUser user = repository.findByCodeAndPassword(code, password);

		if (user != null) {
			logger.info("Verifier authenticated. Generating OTP...");
			String otp = generateOTP();
			// otpGenerator.generateOTP(user.getMobile(), otp);

			user.setOtp(otp);
			repository.save(user);

			logger.info("OTP generated and sent to verifier: " + user.getMobile());
		} else {
			logger.warn("Authentication failed for verifier with code: " + code);
		}
		return user;
	}

	public VerifierUser authenticateVerifierOTP(String otp) {
		logger.info("Authenticating OTP: " + otp);

		VerifierUser user = repository.findByOtp(otp);
		if (user == null) {
			logger.warn("No verifier found for OTP: " + otp);
			return null;
		}

		logger.info("OTP verified successfully for verifier: " + user.getCode());
		return user;
	}

	private static String generateOTP() {
		SecureRandom secureRandom = new SecureRandom();
		int otp = 100000 + secureRandom.nextInt(900000); // Generates a number between 100000 and 999999
		return String.valueOf(otp);
	}

	public VerifierUser reTypePassword(RetypePasswod request) {
		VerifierUser response = repository.findByPasswordAndCode(request.getOldPassword(), request.getCode());
		if (response != null) {
			response.setPassword(request.getNewPassword());
			response.setPasswordChanged("true");
			return repository.save(response);
		}
		return response;
	}

	public List<GetMatchedDetails> getPensionersByVerifyingOfficerCodeByVerified(String verifyingOfficerCode,
			String dept) {
		List<Object[]> result = repository.findPensionersByVerifyingOfficerCodeVerified(verifyingOfficerCode, dept);

		List<GetMatchedDetails> detailsList = new ArrayList<>();
		int count = 1;
		for (Object[] row : result) {
			GetMatchedDetails details = new GetMatchedDetails();
			details.setPensionerId(row[0] != null ? row[0].toString() : null);

			details.setPensionerName(row[1] != null ? row[1].toString() : null);

			details.setPensionerType(row[2] != null ? row[2].toString() : null);

			details.setStatus(row[3] != null ? row[3].toString() : null);
			details.setSubmittedDate(row[4] != null ? row[4].toString() : null);

			details.setSLNo(count++);
			detailsList.add(details);
		}

		return detailsList;
	}

	public List<GetMatchedDetails> getPensionersByVerifyingOfficerCodeByVerifierRejected(String verifyingOfficerCode,
			String dept) {
		List<Object[]> result = repository.findPensionersByVerifyingOfficerCodeVerifierRejected(verifyingOfficerCode,
				dept);

		List<GetMatchedDetails> detailsList = new ArrayList<>();
		int count = 1;
		for (Object[] row : result) {
			GetMatchedDetails details = new GetMatchedDetails();
			details.setPensionerId(row[0] != null ? row[0].toString() : null);

			details.setPensionerName(row[1] != null ? row[1].toString() : null);

			details.setPensionerType(row[2] != null ? row[2].toString() : null);

			details.setStatus(row[3] != null ? row[3].toString() : null);
			details.setSubmittedDate(row[4] != null ? row[4].toString() : null);

			details.setSLNo(count++);
			detailsList.add(details);
		}

		return detailsList;
	}

	public List<MatchedDetails> getPensionersByPensionerIdByVerifiedDisplay(String pensionerId, String dept,
			String verifyingOfficerCode) {
		List<Object[]> result = repository.findPensionersByPensionerIdAndStatusVerified(pensionerId, dept,
				verifyingOfficerCode);

		List<MatchedDetails> detailsList = new ArrayList<>();

		for (Object[] row : result) {
			MatchedDetails details = new MatchedDetails();
			String penId = row[0] != null ? row[0].toString() : null;
			String depCode = row[9] != null ? row[9].toString() : null;
			String uuid = row[8] != null ? row[8].toString() : null;

			String departmentPhoto = utils.getPensionerImageAsBase64PNG(depCode, "0" + pensionerId);
			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64PNG(depCode, pensionerId);
			}
			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64JPG(depCode, "0" + pensionerId);

			}
			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64JPG(depCode, pensionerId);

			}

			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64JPEG(depCode, "0" + pensionerId);

			}
			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64JPEG(depCode, pensionerId);

			}

			details.setDepartmentPhoto(departmentPhoto);
			String inputPhoto = null;
			try {

				inputPhoto = utils.getImageByUuid(uuid, penId);
			} catch (Exception e) {
			}
			details.setPensionerId(row[0] != null ? row[0].toString() : null);
			details.setPpoId(row[1] != null ? row[1].toString() : null);
			details.setPensionerName(row[2] != null ? row[2].toString() : null);
			details.setMobile(row[3] != null ? row[3].toString() : null);

			details.setPhotoMatchStatus(row[4] != null ? row[4].toString() : null);
			details.setPhotoMatchScore(row[5] != null ? row[5].toString() : null);

			details.setDgStatus(row[6] != null ? row[6].toString() : null);

			details.setStatus(row[7] != null ? row[7].toString() : null);
			// details.setInputPhoto(row[7] != null ? row[7].toString() : null);
			details.setInputPhoto(inputPhoto);
			details.setDepartmentName(row[9] != null ? row[9].toString() : null);

			details.setPensionerType(row[10] != null ? row[10].toString() : null);
			details.setUnitCode(row[11] != null ? row[11].toString() : null);
			details.setSubmittedDate(row[12] != null ? row[12].toString() : null);
			detailsList.add(details);
		}

		return detailsList;
	}

	public List<MatchedDetails> getPensionersByPensionerIdByVerifierRejectedDisplay(String pensionerId, String dept,
			String verifyingOfficerCode) {
		List<Object[]> result = repository.findPensionersByPensionerIdAndStatusVerifierRejectedDisplay(pensionerId,
				dept, verifyingOfficerCode);

		List<MatchedDetails> detailsList = new ArrayList<>();

		for (Object[] row : result) {
			MatchedDetails details = new MatchedDetails();
			String penId = row[0] != null ? row[0].toString() : null;
			String depCode = row[9] != null ? row[9].toString() : null;
			String uuid = row[8] != null ? row[8].toString() : null;

			String departmentPhoto = utils.getPensionerImageAsBase64PNG(depCode, "0" + pensionerId);
			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64PNG(depCode, pensionerId);
			}
			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64JPG(depCode, "0" + pensionerId);

			}
			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64JPG(depCode, pensionerId);

			}

			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64JPEG(depCode, "0" + pensionerId);

			}
			if (departmentPhoto == null) {
				departmentPhoto = utils.getPensionerImageAsBase64JPEG(depCode, pensionerId);

			}

			details.setDepartmentPhoto(departmentPhoto);
			String inputPhoto = null;
			try {

				inputPhoto = utils.getImageByUuid(uuid, penId);
			} catch (Exception e) {
			}
			details.setPensionerId(row[0] != null ? row[0].toString() : null);
			details.setPpoId(row[1] != null ? row[1].toString() : null);
			details.setPensionerName(row[2] != null ? row[2].toString() : null);
			details.setMobile(row[3] != null ? row[3].toString() : null);

			details.setPhotoMatchStatus(row[4] != null ? row[4].toString() : null);
			details.setPhotoMatchScore(row[5] != null ? row[5].toString() : null);

			details.setDgStatus(row[6] != null ? row[6].toString() : null);

			details.setStatus(row[7] != null ? row[7].toString() : null);
			// details.setInputPhoto(row[7] != null ? row[7].toString() : null);
			details.setInputPhoto(inputPhoto);
			details.setDepartmentName(row[9] != null ? row[9].toString() : null);

			details.setPensionerType(row[10] != null ? row[10].toString() : null);
			details.setUnitCode(row[11] != null ? row[11].toString() : null);
			details.setSubmittedDate(row[12] != null ? row[12].toString() : null);
			detailsList.add(details);
		}

		return detailsList;
	}

}
