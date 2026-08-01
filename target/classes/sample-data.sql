-- Sample Data SQL Script for Testing
-- This script contains sample data for testing the College Coding Contest Platform
-- Run this after the schema.sql to populate the database with test data

-- Insert Sample Participants
INSERT INTO participants (participant_id, student_name, department, year, email, language_selected, current_score, current_status, online_status, created_at, updated_at) VALUES
('PART001', 'John Doe', 'Computer Science', 3, 'john.doe@college.edu', 'JAVA', 150, 'ACTIVE', false, NOW(), NOW()),
('PART002', 'Jane Smith', 'Information Technology', 2, 'jane.smith@college.edu', 'PYTHON', 200, 'ACTIVE', false, NOW(), NOW()),
('PART003', 'Bob Johnson', 'Computer Science', 4, 'bob.johnson@college.edu', 'C', 100, 'ACTIVE', false, NOW(), NOW()),
('PART004', 'Alice Williams', 'Electronics', 3, 'alice.williams@college.edu', 'JAVA', 250, 'ACTIVE', false, NOW(), NOW()),
('PART005', 'Charlie Brown', 'Computer Science', 2, 'charlie.brown@college.edu', 'PYTHON', 50, 'ACTIVE', false, NOW(), NOW());

-- Insert Sample Questions
INSERT INTO questions (contest_id, question_order, title, description, input_format, output_format, constraints, explanation, difficulty, positive_marks, negative_marks, time_limit_seconds, memory_limit_mb, created_at, updated_at) VALUES
(1, 1, 'Two Sum', 'Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target.', 'First line: n (size of array)\nSecond line: n space-separated integers\nThird line: target', 'Two space-separated indices', '2 <= nums.length <= 10^4\n-10^9 <= nums[i] <= 10^9\n-10^9 <= target <= 10^9', 'Use a hash map to store seen numbers and their indices for O(n) time complexity.', 'EASY', 100, 20, 1, 256, NOW(), NOW()),
(1, 2, 'Reverse String', 'Write a function that reverses a string. The input string is given as an array of characters s.', 'First line: n (length of string)\nSecond line: string s', 'Reversed string', '1 <= s.length <= 10^5\ns[i] is a printable ASCII character', 'Use two pointers, one at start and one at end, swapping characters until they meet.', 'EASY', 100, 20, 1, 256, NOW(), NOW()),
(1, 3, 'Palindrome Number', 'Given an integer x, return true if x is a palindrome, and false otherwise.', 'Single line: integer x', 'true or false', '-2^31 <= x <= 2^31 - 1', 'Reverse the number and compare with original, or convert to string and check.', 'EASY', 100, 20, 1, 256, NOW(), NOW()),
(1, 4, 'Maximum Subarray', 'Given an integer array nums, find the contiguous subarray which has the largest sum and return its sum.', 'First line: n (size of array)\nSecond line: n space-separated integers', 'Maximum sum', '1 <= nums.length <= 10^5\n-10^4 <= nums[i] <= 10^4', 'Use Kadane\'s algorithm to find maximum subarray sum in O(n) time.', 'MEDIUM', 200, 40, 2, 256, NOW(), NOW()),
(1, 5, 'Longest Substring Without Repeating Characters', 'Given a string s, find the length of the longest substring without repeating characters.', 'Single line: string s', 'Length of longest substring', '0 <= s.length <= 5 * 10^4', 'Use a sliding window approach with a hash set to track characters in current window.', 'MEDIUM', 200, 40, 2, 256, NOW(), NOW());

-- Insert Sample Test Cases for Question 1 (Two Sum)
INSERT INTO test_cases (question_id, input_data, expected_output, visibility, created_at, updated_at) VALUES
(1, '5\n2 7 11 15\n9', '0 1', 'SAMPLE', NOW(), NOW()),
(1, '3\n3 2 4\n6', '1 2', 'SAMPLE', NOW(), NOW()),
(1, '3\n3 3\n6', '0 1', 'HIDDEN', NOW(), NOW()),
(1, '10\n1 2 3 4 5 6 7 8 9 10\n19', '8 9', 'HIDDEN', NOW(), NOW());

-- Insert Sample Test Cases for Question 2 (Reverse String)
INSERT INTO test_cases (question_id, input_data, expected_output, visibility, created_at, updated_at) VALUES
(2, '5\nhello', 'olleh', 'SAMPLE', NOW(), NOW()),
(2, '3\nabc', 'cba', 'SAMPLE', NOW(), NOW()),
(2, '1\na', 'a', 'HIDDEN', NOW(), NOW()),
(2, '0\n', '', 'HIDDEN', NOW(), NOW());

-- Insert Sample Test Cases for Question 3 (Palindrome Number)
INSERT INTO test_cases (question_id, input_data, expected_output, visibility, created_at, updated_at) VALUES
(3, '121', 'true', 'SAMPLE', NOW(), NOW()),
(3, '-121', 'false', 'SAMPLE', NOW(), NOW()),
(3, '10', 'false', 'HIDDEN', NOW(), NOW()),
(3, '0', 'true', 'HIDDEN', NOW(), NOW());

-- Insert Sample Test Cases for Question 4 (Maximum Subarray)
INSERT INTO test_cases (question_id, input_data, expected_output, visibility, created_at, updated_at) VALUES
(4, '9\n-2 1 -3 4 -1 2 1 -5 4', '6', 'SAMPLE', NOW(), NOW()),
(4, '1\n1', '1', 'SAMPLE', NOW(), NOW()),
(4, '5\n5 4 -1 7 8', '23', 'HIDDEN', NOW(), NOW()),
(4, '4\n-1 -2 -3 -4', '-1', 'HIDDEN', NOW(), NOW());

-- Insert Sample Test Cases for Question 5 (Longest Substring)
INSERT INTO test_cases (question_id, input_data, expected_output, visibility, created_at, updated_at) VALUES
(5, 'abcabcbb', '3', 'SAMPLE', NOW(), NOW()),
(5, 'bbbbb', '1', 'SAMPLE', NOW(), NOW()),
(5, 'pwwkew', '3', 'HIDDEN', NOW(), NOW()),
(5, '', '0', 'HIDDEN', NOW(), NOW());

-- Insert Sample Submissions
INSERT INTO submissions (participant_id, question_id, language, source_code, verdict, score_awarded, execution_time, memory_used, submission_time, created_at, updated_at) VALUES
(1, 1, 'JAVA', 'class Solution {\n    public int[] twoSum(int[] nums, int target) {\n        Map<Integer, Integer> map = new HashMap<>();\n        for (int i = 0; i < nums.length; i++) {\n            int complement = target - nums[i];\n            if (map.containsKey(complement)) {\n                return new int[]{map.get(complement), i};\n            }\n            map.put(nums[i], i);\n        }\n        return new int[]{};\n    }\n}', 'ACCEPTED', 100, 0.5, 32, NOW(), NOW(), NOW()),
(1, 2, 'JAVA', 'class Solution {\n    public void reverseString(char[] s) {\n        int left = 0, right = s.length - 1;\n        while (left < right) {\n            char temp = s[left];\n            s[left] = s[right];\n            s[right] = temp;\n            left++;\n            right--;\n        }\n    }\n}', 'ACCEPTED', 100, 0.3, 16, NOW(), NOW(), NOW()),
(2, 1, 'PYTHON', 'def twoSum(nums, target):\n    seen = {}\n    for i, num in enumerate(nums):\n        complement = target - num\n        if complement in seen:\n            return [seen[complement], i]\n        seen[num] = i\n    return []', 'ACCEPTED', 100, 0.4, 24, NOW(), NOW(), NOW()),
(2, 3, 'PYTHON', 'def isPalindrome(x):\n    return str(x) == str(x)[::-1]', 'ACCEPTED', 100, 0.2, 12, NOW(), NOW(), NOW()),
(3, 1, 'C', '#include <stdio.h>\n#include <stdlib.h>\n\nint* twoSum(int* nums, int numsSize, int target, int* returnSize) {\n    int* result = (int*)malloc(2 * sizeof(int));\n    for (int i = 0; i < numsSize; i++) {\n        for (int j = i + 1; j < numsSize; j++) {\n            if (nums[i] + nums[j] == target) {\n                result[0] = i;\n                result[1] = j;\n                *returnSize = 2;\n                return result;\n            }\n        }\n    }\n    *returnSize = 0;\n    return NULL;\n}', 'ACCEPTED', 100, 1.2, 16, NOW(), NOW(), NOW());

-- Insert Sample Scores
INSERT INTO scores (participant_id, question_id, score_awarded, attempts, first_solved_at, created_at, updated_at) VALUES
(1, 1, 100, 1, NOW(), NOW(), NOW()),
(1, 2, 100, 1, NOW(), NOW(), NOW()),
(2, 1, 100, 1, NOW(), NOW(), NOW()),
(2, 3, 100, 1, NOW(), NOW(), NOW()),
(3, 1, 100, 1, NOW(), NOW(), NOW());

-- Insert Sample Leaderboard Entries
INSERT INTO leaderboard (participant_id, solved_questions, total_score, penalty, created_at, updated_at) VALUES
(1, 2, 200, 0, NOW(), NOW()),
(2, 2, 200, 0, NOW(), NOW()),
(3, 1, 100, 0, NOW(), NOW()),
(4, 0, 0, 0, NOW(), NOW()),
(5, 0, 0, 0, NOW(), NOW());

-- Insert Sample Announcements
INSERT INTO announcements (contest_id, title, message, priority, created_by, created_at, updated_at) VALUES
(1, 'Contest Starting Soon', 'The coding contest will begin in 10 minutes. Please select your programming language before the contest starts.', 'HIGH', 'ADMIN001', NOW(), NOW()),
(1, 'Welcome', 'Welcome to the College Coding Championship! Good luck to all participants.', 'NORMAL', 'ADMIN001', NOW(), NOW());

-- Insert Sample Contest Logs
INSERT INTO contest_logs (contest_id, action, performed_by, details, timestamp, created_at, updated_at) VALUES
(1, 'CONTEST_CREATED', 'ADMIN001', 'Contest created with initial settings', NOW(), NOW(), NOW()),
(1, 'QUESTION_ADDED', 'ADMIN001', 'Added 5 questions to the contest', NOW(), NOW(), NOW()),
(1, 'ANNOUNCEMENT_POSTED', 'ADMIN001', 'Posted welcome announcement', NOW(), NOW(), NOW());
