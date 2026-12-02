package in.johnrafaellim.expensetrackerapi.service;

import in.johnrafaellim.expensetrackerapi.entity.User;
import in.johnrafaellim.expensetrackerapi.entity.UserModel;

public interface UserService {

    User createUser(UserModel user);

    User read(Long id);

    User update(User user, Long id);

    void delete(Long id);

    User getLoggedInUser();

}
